package com.procureflow.backend.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.procureflow.backend.application.port.in.AuthenticationUseCase.SessionGrant;
import com.procureflow.backend.domain.model.Role;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

class JwtAccessTokensTest {

    private static final Instant NOW = Instant.parse("2026-12-01T08:00:00Z");
    private final String key = randomKey();
    private final SessionGrant grant = new SessionGrant(UUID.randomUUID(), Role.MANAGER, NOW.plusSeconds(900), "");

    @Test
    void issuesStatelessClaimsConvertsRoleAuthorityAndRejectsWrongKeyIssuerAudienceOrExpiry() {
        AtomicReference<Instant> currentTime = new AtomicReference<>(NOW);
        Clock mutableClock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return currentTime.get();
            }
        };

        JwtAccessTokens service = new JwtAccessTokens(key, "tadbir", "tadbir-api", true, mutableClock);
        String valid = service.issue(grant).accessToken();
        Jwt decoded = service.decode(valid);

        assertEquals(grant.accountId().toString(), decoded.getSubject());
        assertEquals("MANAGER", decoded.getClaimAsString("role"));
        assertEquals("tadbir", decoded.getClaimAsString("iss"));
        assertEquals(List.of("tadbir-api"), decoded.getAudience());
        assertEquals(NOW, decoded.getIssuedAt());
        assertEquals(NOW.plusSeconds(900), decoded.getExpiresAt());
        assertNotNull(decoded.getId());
        assertNull(decoded.getClaim("sid"));

        JwtAuthenticationConverter converter = new AuthSecurityConfiguration().jwtAuthenticationConverter();
        AbstractAuthenticationToken authentication = converter.convert(decoded);
        assertEquals(grant.accountId().toString(), authentication.getName());
        List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();
        assertTrue(authorities.contains("ROLE_MANAGER"));
        assertFalse(authorities.contains("ROLE_ADMIN"));

        assertThrows(JwtException.class, () -> service.decode(service(randomKey(), "tadbir", "tadbir-api").issue(grant).accessToken()));
        assertThrows(JwtException.class, () -> service.decode(service(key, "other-issuer", "tadbir-api").issue(grant).accessToken()));
        assertThrows(JwtException.class, () -> service.decode(service(key, "tadbir", "other-audience").issue(grant).accessToken()));

        currentTime.set(NOW.plus(Duration.ofMinutes(15)));
        assertThrows(JwtException.class, () -> service.decode(valid));
    }

    @Test
    void rejectsTokensWithMissingOrInvalidJtiSubRoleFutureIatOrExcessiveLifetime() {
        JwtAccessTokens service = service(key, "tadbir", "tadbir-api");
        JwtEncoder rawEncoder = NimbusJwtEncoder.withSecretKey(
                new SecretKeySpec(Base64.getDecoder().decode(key), "HmacSHA256"))
                .algorithm(MacAlgorithm.HS256)
                .build();

        String missingJti = encode(rawEncoder, baseClaims().build());
        String invalidJti = encode(rawEncoder, baseClaims().id("not-a-uuid").build());
        String invalidSub = encode(rawEncoder, baseClaims().id(UUID.randomUUID().toString()).subject("not-a-uuid").build());
        String unknownRole = encode(rawEncoder, baseClaims().id(UUID.randomUUID().toString()).claim("role", "SUPERUSER").build());
        String futureIat = encode(rawEncoder, baseClaims().id(UUID.randomUUID().toString()).issuedAt(NOW.plusSeconds(10)).build());
        String tooLong = encode(rawEncoder, baseClaims().id(UUID.randomUUID().toString()).expiresAt(NOW.plusSeconds(901)).build());

        assertThrows(JwtException.class, () -> service.decode(missingJti));
        assertThrows(JwtException.class, () -> service.decode(invalidJti));
        assertThrows(JwtException.class, () -> service.decode(invalidSub));
        assertThrows(JwtException.class, () -> service.decode(unknownRole));
        assertThrows(JwtException.class, () -> service.decode(futureIat));
        assertThrows(JwtException.class, () -> service.decode(tooLong));
    }

    @Test
    void productionRejectsMissingAndInvalidSigningKeysAndLocalAuthFailsClosed() {
        assertThrows(IllegalArgumentException.class, () -> service("", "tadbir", "tadbir-api"));
        assertThrows(IllegalArgumentException.class, () -> service("not-base64?", "tadbir", "tadbir-api"));
        assertThrows(IllegalArgumentException.class, () -> service("dGVzdA==", "tadbir", "tadbir-api"));

        JwtAccessTokens unconfigured = new JwtAccessTokens("", "tadbir", "tadbir-api", false, Clock.fixed(NOW, ZoneOffset.UTC));
        assertFalse(unconfigured.configured());
        assertThrows(JwtException.class, () -> unconfigured.decode("any.jwt.token"));
    }

    private JwtClaimsSet.Builder baseClaims() {
        return JwtClaimsSet.builder()
                .issuer("tadbir")
                .audience(List.of("tadbir-api"))
                .subject(grant.accountId().toString())
                .claim("role", "MANAGER")
                .issuedAt(NOW)
                .expiresAt(NOW.plusSeconds(900));
    }

    private static String encode(JwtEncoder encoder, JwtClaimsSet claims) {
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    private JwtAccessTokens service(String secret, String issuer, String audience) {
        return new JwtAccessTokens(secret, issuer, audience, true, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static String randomKey() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
