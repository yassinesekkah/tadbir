package com.procureflow.backend.infrastructure.adapter.in.web;

import com.procureflow.backend.application.port.in.AuthenticationUseCase;
import com.procureflow.backend.application.port.in.AuthenticationUseCase.SessionGrant;
import com.procureflow.backend.infrastructure.security.JwtAccessTokens;
import com.procureflow.backend.infrastructure.security.JwtAccessTokens.AccessToken;
import com.procureflow.backend.infrastructure.security.LoginRateLimiter;
import com.procureflow.backend.infrastructure.security.UserAccountDetailsService.AuthenticatedAccount;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class AuthController {

    private static final String REFRESH_COOKIE = "__Secure-tadbir-refresh";
    private static final String SESSION_PATH = "/api/auth/session";

    private final AuthenticationManager authenticationManager;
    private final AuthenticationUseCase authentication;
    private final JwtAccessTokens accessTokens;
    private final LoginRateLimiter rateLimiter;
    private final Clock clock;

    AuthController(AuthenticationManager authenticationManager, AuthenticationUseCase authentication,
                   JwtAccessTokens accessTokens, LoginRateLimiter rateLimiter, Clock clock) {
        this.authenticationManager = authenticationManager;
        this.authentication = authentication;
        this.accessTokens = accessTokens;
        this.rateLimiter = rateLimiter;
        this.clock = clock;
    }

    @GetMapping("/auth/csrf")
    CsrfResponse csrf(CsrfToken csrf) {
        return new CsrfResponse(csrf.getToken());
    }

    @PostMapping("/auth/login")
    ResponseEntity<?> login(@RequestBody LoginRequest credentials, HttpServletRequest request) {
        if (!accessTokens.configured()) {
            return problem(HttpStatus.SERVICE_UNAVAILABLE, "AUTHENTICATION_UNAVAILABLE");
        }
        String username = credentials.username() == null ? "" : credentials.username();
        if (!rateLimiter.allow(request.getRemoteAddr(), username.length() <= 254 ? username : "")) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).header(HttpHeaders.RETRY_AFTER, "60")
                    .body(error(HttpStatus.TOO_MANY_REQUESTS, "LOGIN_RATE_LIMITED"));
        }
        if (username.isBlank() || credentials.password() == null) {
            return problem(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        }
        Authentication authenticated;
        try {
            authenticated = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(username, credentials.password()));
        } catch (AuthenticationException failure) {
            return problem(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        }
        AuthenticatedAccount principal = (AuthenticatedAccount) authenticated.getPrincipal();
        return accessResponse(authentication.openSession(principal.accountId()), "INVALID_CREDENTIALS");
    }

    @PostMapping("/auth/session/refresh")
    ResponseEntity<?> refresh(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        if (!accessTokens.configured()) {
            return problem(HttpStatus.SERVICE_UNAVAILABLE, "AUTHENTICATION_UNAVAILABLE");
        }
        Optional<SessionGrant> grant = authentication.refresh(refreshToken);
        if (grant.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).header(HttpHeaders.SET_COOKIE, clearedCookie())
                    .body(error(HttpStatus.UNAUTHORIZED, "INVALID_SESSION"));
        }
        return accessResponse(grant, "INVALID_SESSION");
    }

    @PostMapping("/auth/session/logout")
    ResponseEntity<Void> logout(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        authentication.logout(refreshToken);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, clearedCookie()).build();
    }

    @GetMapping("/current-actor")
    ResponseEntity<?> currentActor(@AuthenticationPrincipal Jwt jwt) {
        UUID accountId = UUID.fromString(jwt.getSubject());
        return authentication.findActiveActor(accountId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> problem(HttpStatus.UNAUTHORIZED, "INVALID_SESSION"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail invalidRequest() {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
    }

    @ExceptionHandler(BadJwtException.class)
    ProblemDetail expiredSession() {
        return error(HttpStatus.UNAUTHORIZED, "INVALID_SESSION");
    }

    private ResponseEntity<?> accessResponse(Optional<SessionGrant> found, String deniedCode) {
        if (found.isEmpty()) {
            return problem(HttpStatus.UNAUTHORIZED, deniedCode);
        }
        SessionGrant grant = found.get();
        AccessToken token = accessTokens.issue(grant);
        Duration remaining = Duration.between(clock.instant(), grant.expiresAt());
        if (remaining.isNegative()) {
            remaining = Duration.ZERO;
        }
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie(grant.refreshToken(), remaining)).body(token);
    }

    private static String cookie(String value, Duration duration) {
        return ResponseCookie.from(REFRESH_COOKIE, value).path(SESSION_PATH)
                .httpOnly(true).secure(true).sameSite("Strict").maxAge(duration).build().toString();
    }

    private static String clearedCookie() {
        return cookie("", Duration.ZERO);
    }

    private static ResponseEntity<ProblemDetail> problem(HttpStatus status, String code) {
        return ResponseEntity.status(status).body(error(status, code));
    }

    private static ProblemDetail error(HttpStatus status, String code) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setProperty("code", code);
        return problem;
    }

    record CsrfResponse(String token) {}

    record LoginRequest(String username, String password) {
        @Override
        public String toString() {
            return "LoginRequest[credentials redacted]";
        }
    }
}
