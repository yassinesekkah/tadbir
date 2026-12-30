package com.procureflow.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verifyNoInteractions;

import com.procureflow.backend.application.port.out.AuthSessionRepositoryPort;
import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.application.service.AccountSessionRevocation;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.infrastructure.adapter.out.security.BCryptPasswordHasher;
import com.procureflow.backend.infrastructure.security.JwtAccessTokens;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
@Testcontainers
class AuthenticationIntegrationTest {

    private static final String PASSWORD = "test-passphrase-tadbir";
    private static final String REFRESH_COOKIE = "__Secure-tadbir-refresh";
    private static final String CSRF_COOKIE = "__Host-tadbir-csrf";
    private static final Instant START = Instant.parse("2026-12-01T08:00:00Z");
    private static final String TEST_SECRET = randomSecret();

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7-bookworm");

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate database;

    @Autowired
    BCryptPasswordHasher passwords;

    @Autowired
    ObjectMapper json;

    @Autowired
    MutableClock clock;

    @Autowired
    AccountSessionRevocation accountLifecycle;

    @MockitoSpyBean
    AuthSessionRepositoryPort sessionRepository;

    @MockitoSpyBean
    UserAccountRepositoryPort accountRepository;

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("app.security.jwt-secret", () -> TEST_SECRET);
    }

    @BeforeEach
    void resetClockAndCounters() {
        // Move forward between cases so the rolling HTTP login limit has no cross-test state.
        clock.advance(Duration.ofDays(8));
    }

    @Test
    void activeAccountCanLoginRefreshAndLogoutWithStatelessJwtAndScopedCookies() throws Exception {
        Account fixture = createAccount(Role.MANAGER, true);
        Csrf csrf = csrf();
        HttpResponse<String> response = login(fixture, PASSWORD, csrf);
        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("cache-control").orElseThrow().contains("no-store"));
        String refreshHeader = response.headers().firstValue("set-cookie").orElseThrow();
        assertTrue(refreshHeader.contains("Path=/api/auth/session"));
        assertTrue(refreshHeader.contains("Secure"));
        assertTrue(refreshHeader.contains("HttpOnly"));
        assertTrue(refreshHeader.contains("SameSite=Strict"));
        assertTrue(refreshHeader.contains("Max-Age=604800"));

        String access = access(response);
        String refresh = cookie(response, REFRESH_COOKIE);
        assertEquals(clock.instant().plusSeconds(900), Instant.parse(json.readTree(response.body()).get("expiresAt").asText()));
        assertFalse(response.body().contains(refresh.substring(refresh.indexOf('=') + 1)));

        HttpResponse<String> identity = actor(access);
        assertEquals(200, identity.statusCode());
        assertEquals(fixture.id().toString(), json.readTree(identity.body()).get("id").asText());
        assertEquals(fixture.departmentId().toString(), json.readTree(identity.body()).get("departmentId").asText());
        assertEquals("MANAGER", json.readTree(identity.body()).get("role").asText());
        assertEquals(401, actor(null).statusCode());

        // Deny-by-default on unknown route authenticates statelessly without touching PostgreSQL.
        clearInvocations(sessionRepository, accountRepository);
        assertEquals(403, send(request("/api/purchase-requests").header("Authorization", "Bearer " + access).GET().build()).statusCode());
        verifyNoInteractions(sessionRepository, accountRepository);

        clock.advance(Duration.ofMinutes(15));
        assertEquals(401, stateless(access).statusCode(), "Expiry must not use JWT decoder clock skew");
        assertEquals(401, actor(access).statusCode());

        HttpResponse<String> refreshed = refresh(refresh, csrf);
        assertEquals(200, refreshed.statusCode());
        String replacement = cookie(refreshed, REFRESH_COOKIE);
        assertNotEquals(refresh, replacement);
        assertEquals(200, stateless(access(refreshed)).statusCode());

        HttpResponse<String> loggedOut = send(authPost("/api/auth/session/logout", csrf, replacement).build());
        assertEquals(204, loggedOut.statusCode());
        assertTrue(loggedOut.headers().firstValue("set-cookie").orElseThrow().contains("Max-Age=0"));
        assertEquals("LOGOUT", reason(fixture));
        assertEquals(401, refresh(replacement, csrf).statusCode());
        // Already-issued stateless access token remains valid until its 15-minute expiry, then fails.
        assertEquals(200, stateless(access(refreshed)).statusCode());
        clock.advance(Duration.ofMinutes(15));
        assertEquals(401, stateless(access(refreshed)).statusCode());
    }

    @Test
    void statelessJwtAuthenticatesProtectedRequestsWithoutDatabaseQueriesAndEnforcesRoles() throws Exception {
        Account manager = createAccount(Role.MANAGER, true);
        Account admin = createAccount(Role.ADMIN, true);
        Csrf csrf = csrf();
        String managerToken = access(login(manager, PASSWORD, csrf));
        String adminToken = access(login(admin, PASSWORD, csrf));

        clearInvocations(sessionRepository, accountRepository);

        HttpResponse<String> managerStateless = stateless(managerToken);
        assertEquals(200, managerStateless.statusCode());
        JsonNode managerBody = json.readTree(managerStateless.body());
        assertEquals(manager.id().toString(), managerBody.get("subject").asText());
        List<String> managerAuthorities = new java.util.ArrayList<>();
        managerBody.get("authorities").forEach(node -> managerAuthorities.add(node.asText()));
        assertTrue(managerAuthorities.contains("ROLE_MANAGER"));
        assertFalse(managerAuthorities.contains("ROLE_ADMIN"));

        HttpResponse<String> managerDenied = adminOnly(managerToken);
        assertEquals(403, managerDenied.statusCode());
        assertEquals("ACCESS_DENIED", json.readTree(managerDenied.body()).get("code").asText());

        HttpResponse<String> adminAllowed = adminOnly(adminToken);
        assertEquals(200, adminAllowed.statusCode());
        assertEquals(admin.id().toString(), json.readTree(adminAllowed.body()).get("subject").asText());

        assertEquals(401, adminOnly(null).statusCode());
        assertEquals(401, stateless("not-a-valid-jwt").statusCode());

        verifyNoInteractions(sessionRepository, accountRepository);
    }

    @Test
    void genericDenialsAndCsrfDoNotExposeAccountStatus() throws Exception {
        Account active = createAccount(Role.MANAGER, true);
        Account inactive = createAccount(Role.MANAGER, false);
        Account absent = new Account(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID().toString());
        Csrf csrf = csrf();

        HttpResponse<String> wrongPassword = login(active, "wrong", csrf);
        HttpResponse<String> overLimitPassword = login(active, "a".repeat(73), csrf);
        HttpResponse<String> inactiveAccount = login(inactive, PASSWORD, csrf);
        HttpResponse<String> absentAccount = login(absent, PASSWORD, csrf);
        assertEquals(401, wrongPassword.statusCode());
        assertEquals(wrongPassword.body(), overLimitPassword.body());
        assertEquals(wrongPassword.body(), inactiveAccount.body());
        assertEquals(wrongPassword.body(), absentAccount.body());
        assertEquals("INVALID_CREDENTIALS", json.readTree(wrongPassword.body()).get("code").asText());
        assertEquals(403, login(active, PASSWORD, null).statusCode());
        assertEquals(403, send(authPost("/api/auth/session/refresh", null, null).build()).statusCode());
        assertEquals(403, send(authPost("/api/auth/session/logout", null, null).build()).statusCode());

        HttpResponse<String> loggedIn = login(active, PASSWORD, csrf);
        String validBearer = access(loggedIn);
        String validRefresh = cookie(loggedIn, REFRESH_COOKIE);
        assertEquals(200, actor(validBearer).statusCode());

        // Bearer Authorization header must never bypass CSRF protection on cookie-authenticated auth endpoints.
        String loginBody = json.writeValueAsString(Map.of("username", active.username(), "password", PASSWORD));
        assertEquals(403, send(request("/api/auth/login")
                .header("Authorization", "Bearer " + validBearer)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginBody))
                .build()).statusCode());
        assertEquals(403, send(request("/api/auth/session/refresh")
                .header("Authorization", "Bearer " + validBearer)
                .header("Cookie", validRefresh)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build()).statusCode());
        assertEquals(403, send(request("/api/auth/session/logout")
                .header("Authorization", "Bearer " + validBearer)
                .header("Cookie", validRefresh)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build()).statusCode());
    }

    @Test
    void concurrentReuseOfOneRefreshCommitsRevocation() throws Exception {
        Account account = createAccount(Role.MANAGER, true);
        Csrf csrf = csrf();
        HttpResponse<String> login = login(account, PASSWORD, csrf);
        assertEquals(200, login.statusCode());
        String cookie = cookie(login, REFRESH_COOKIE);
        HttpRequest request = authPost("/api/auth/session/refresh", csrf, cookie).build();
        CompletableFuture<HttpResponse<String>> first = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        CompletableFuture<HttpResponse<String>> second = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        List<HttpResponse<String>> responses = List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
        assertEquals(List.of(200, 401), responses.stream().map(HttpResponse::statusCode).sorted().toList());

        HttpResponse<String> winner = responses.stream().filter(r -> r.statusCode() == 200).findFirst().orElseThrow();
        assertNotEquals(access(login), access(winner));
        assertEquals("REFRESH_REPLAY", reason(account));
        assertEquals(401, refresh(cookie(winner, REFRESH_COOKIE), csrf).statusCode());
        // Already-issued stateless JWT expires at its 15-minute deadline and cannot be renewed.
        clock.advance(Duration.ofMinutes(15));
        assertEquals(401, stateless(access(winner)).statusCode());
    }

    @Test
    void refreshCannotExtendTheSevenDaySessionAndJwtStopsAtItsDeadline() throws Exception {
        Account account = createAccount(Role.MANAGER, true);
        Csrf csrf = csrf();
        HttpResponse<String> login = login(account, PASSWORD, csrf);
        assertEquals(200, login.statusCode());
        Instant end = clock.instant().plus(Duration.ofDays(7));
        assertEquals(end, database.queryForObject("select expires_at from auth_sessions where user_account_id = ?",
                OffsetDateTime.class, account.id()).toInstant());
        clock.advance(Duration.ofDays(7).minusSeconds(70));

        HttpResponse<String> replacement = refresh(cookie(login, REFRESH_COOKIE), csrf);
        assertEquals(200, replacement.statusCode());
        assertEquals(end, Instant.parse(json.readTree(replacement.body()).get("expiresAt").asText()));
        assertEquals(200, stateless(access(replacement)).statusCode());
        clock.advance(Duration.ofSeconds(70));
        assertEquals(401, stateless(access(replacement)).statusCode());
        assertEquals(401, refresh(cookie(replacement, REFRESH_COOKIE), csrf).statusCode());
    }

    @Test
    void accountDeactivationRevokesAllSessionsAndPreventsLoginAndRefreshEvenAfterReactivation() throws Exception {
        Account account = createAccount(Role.MANAGER, true);
        Csrf csrf = csrf();
        HttpResponse<String> first = login(account, PASSWORD, csrf);
        HttpResponse<String> second = login(account, PASSWORD, csrf);
        assertEquals(200, first.statusCode());
        assertEquals(200, second.statusCode());
        assertTrue(accountLifecycle.deactivate(account.id()));
        assertEquals(2L, database.queryForObject("""
                select count(*) from auth_sessions
                where user_account_id = ? and revoked_at is not null and revocation_reason = 'ACCOUNT_DISABLED'
                """, Long.class, account.id()));
        assertEquals(401, refresh(cookie(second, REFRESH_COOKIE), csrf).statusCode());
        assertEquals(401, login(account, PASSWORD, csrf).statusCode());
        assertEquals(401, actor(access(first)).statusCode());

        // Reactivating the account never restores previously revoked sessions.
        database.update("update user_accounts set active = true where id = ?", account.id());
        assertEquals(401, refresh(cookie(second, REFRESH_COOKIE), csrf).statusCode());
        assertEquals(200, login(account, PASSWORD, csrf).statusCode());

        // An already-issued stateless JWT expires at its 15-minute deadline.
        clock.advance(Duration.ofMinutes(15));
        assertEquals(401, stateless(access(first)).statusCode());
    }

    @Test
    void successiveLoginAttemptsAreLimited() throws Exception {
        Account absent = new Account(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID().toString());
        Csrf csrf = csrf();
        for (int i = 0; i < 10; i++) {
            assertEquals(401, login(absent, PASSWORD, csrf).statusCode());
        }
        HttpResponse<String> limited = login(absent, PASSWORD, csrf);
        assertEquals(429, limited.statusCode());
        assertEquals("LOGIN_RATE_LIMITED", json.readTree(limited.body()).get("code").asText());
        assertEquals("60", limited.headers().firstValue("retry-after").orElseThrow());
    }

    private Account createAccount(Role role, boolean active) {
        UUID account = UUID.randomUUID();
        UUID department = UUID.randomUUID();
        String username = role.name().toLowerCase() + "-" + account;
        database.update("insert into departments (id, name) values (?, ?)", department, "Example department");
        database.update("""
                insert into user_accounts (id, department_id, username, full_name, role, active, password_hash)
                values (?, ?, ?, ?, ?, ?, ?)
                """, account, department, username, "Test " + role.name(), role.name(), active, passwords.hash(PASSWORD));
        return new Account(account, department, username);
    }

    private String reason(Account account) {
        return database.queryForObject("select revocation_reason from auth_sessions where user_account_id = ?",
                String.class, account.id());
    }

    private Csrf csrf() throws Exception {
        HttpResponse<String> response = send(request("/api/auth/csrf").GET().build());
        assertEquals(200, response.statusCode());
        String header = response.headers().firstValue("set-cookie").orElseThrow();
        assertTrue(header.contains("Path=/"));
        assertTrue(header.contains("Secure") && header.contains("HttpOnly") && header.contains("SameSite=Strict"));
        return new Csrf(cookie(response, CSRF_COOKIE), json.readTree(response.body()).get("token").asText());
    }

    private HttpResponse<String> login(Account account, String password, Csrf csrf) throws Exception {
        String body = json.writeValueAsString(Map.of("username", account.username(), "password", password));
        return send(authPost("/api/auth/login", csrf, null)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build());
    }

    private HttpResponse<String> actor(String accessToken) throws Exception {
        return getProtected("/api/current-actor", accessToken);
    }

    private HttpResponse<String> stateless(String accessToken) throws Exception {
        return getProtected("/test/stateless", accessToken);
    }

    private HttpResponse<String> adminOnly(String accessToken) throws Exception {
        return getProtected("/test/admin-only", accessToken);
    }

    private HttpResponse<String> getProtected(String path, String accessToken) throws Exception {
        HttpRequest.Builder request = request(path).GET();
        if (accessToken != null) {
            request.header("Authorization", "Bearer " + accessToken);
        }
        return send(request.build());
    }

    private HttpResponse<String> refresh(String token, Csrf csrf) throws Exception {
        return send(authPost("/api/auth/session/refresh", csrf, token).build());
    }

    private HttpRequest.Builder authPost(String endpoint, Csrf csrf, String refresh) {
        HttpRequest.Builder request = request(endpoint).POST(HttpRequest.BodyPublishers.noBody());
        if (csrf != null) {
            request.header("X-XSRF-TOKEN", csrf.token());
            request.header("Cookie", refresh == null ? csrf.cookie() : csrf.cookie() + "; " + refresh);
        }
        return request;
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).timeout(Duration.ofSeconds(20));
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private String access(HttpResponse<String> response) {
        JsonNode token = json.readTree(response.body()).get("accessToken");
        return token.asText();
    }

    private static String cookie(HttpResponse<?> response, String name) {
        return response.headers().allValues("set-cookie").stream()
                .filter(header -> header.startsWith(name + "="))
                .map(header -> header.split(";", 2)[0])
                .findFirst().orElseThrow();
    }

    private static String randomSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private record Account(UUID id, UUID departmentId, String username) {}

    private record Csrf(String cookie, String token) {}

    @TestConfiguration
    static class TestSecuritySetup {

        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock();
        }

        @Bean
        @Order(0)
        SecurityFilterChain testEndpointsSecurity(HttpSecurity http, JwtAccessTokens accessTokens,
                                                  JwtAuthenticationConverter jwtAuthenticationConverter,
                                                  ObjectMapper json) throws Exception {
            return http
                    .securityMatcher("/test/**")
                    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(routes -> routes.anyRequest().authenticated())
                    .oauth2ResourceServer(resource -> resource
                            .authenticationEntryPoint((req, res, ex) -> {
                                res.setStatus(HttpStatus.UNAUTHORIZED.value());
                                res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                                json.writeValue(res.getOutputStream(), Map.of("code", "AUTHENTICATION_REQUIRED"));
                            })
                            .jwt(jwt -> jwt.decoder(accessTokens)
                                    .jwtAuthenticationConverter(jwtAuthenticationConverter)))
                    .exceptionHandling(errors -> errors
                            .authenticationEntryPoint((req, res, ex) -> {
                                res.setStatus(HttpStatus.UNAUTHORIZED.value());
                                res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                                json.writeValue(res.getOutputStream(), Map.of("code", "AUTHENTICATION_REQUIRED"));
                            })
                            .accessDeniedHandler((req, res, ex) -> {
                                res.setStatus(HttpStatus.FORBIDDEN.value());
                                res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                                json.writeValue(res.getOutputStream(), Map.of("code", "ACCESS_DENIED"));
                            }))
                    .build();
        }

        @RestController
        @RequestMapping("/test")
        static class TestProtectedController {

            @GetMapping("/stateless")
            Map<String, Object> stateless(@AuthenticationPrincipal Jwt jwt, Authentication authentication) {
                return Map.of(
                        "subject", jwt.getSubject(),
                        "authorities", authentication.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority).toList());
            }

            @GetMapping("/admin-only")
            @PreAuthorize("hasRole('ADMIN')")
            Map<String, Object> adminOnly(@AuthenticationPrincipal Jwt jwt) {
                return Map.of("subject", jwt.getSubject());
            }
        }
    }

    static final class MutableClock extends Clock {
        private final AtomicReference<Instant> time = new AtomicReference<>(START);

        void advance(Duration duration) {
            time.updateAndGet(instant -> instant.plus(duration));
        }

        @Override
        public Instant instant() {
            return time.get();
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(instant(), zone);
        }
    }
}
