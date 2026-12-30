package com.procureflow.backend.infrastructure.security;

import com.procureflow.backend.application.port.in.AuthenticationUseCase.SessionGrant;
import com.procureflow.backend.domain.model.Role;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

@Component
public class JwtAccessTokens implements JwtDecoder {

    private static final Duration ACCESS_DURATION = Duration.ofMinutes(15);
    private static final MacAlgorithm ALGORITHM = MacAlgorithm.HS256;
    private static final Set<String> VALID_ROLES = Set.of(
            Role.ADMIN.name(), Role.MANAGER.name(), Role.FINANCE.name(), Role.BUYER.name());

    private final String issuer;
    private final String audience;
    private final Clock clock;
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    JwtAccessTokens(@Value("${app.security.jwt-secret}") String configuredSecret,
                    @Value("${app.security.jwt-issuer}") String issuer,
                    @Value("${app.security.jwt-audience}") String audience,
                    @Value("${app.security.jwt-required:false}") boolean keyRequired,
                    Clock clock) {
        this.issuer = issuer;
        this.audience = audience;
        this.clock = clock;
        if (configuredSecret.isBlank()) {
            if (keyRequired) {
                throw new IllegalArgumentException("APP_JWT_SECRET is required for authentication");
            }
            // The existing dev bootstrap and health endpoint remain usable before auth is configured.
            encoder = null;
            decoder = null;
            return;
        }
        SecretKey key = signingKey(configuredSecret);
        encoder = NimbusJwtEncoder.withSecretKey(key).algorithm(ALGORITHM).build();
        NimbusJwtDecoder nimbus = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(ALGORITHM).build();
        nimbus.setJwtValidator(validator());
        decoder = nimbus;
    }

    public boolean configured() {
        return encoder != null;
    }

    public AccessToken issue(SessionGrant session) {
        Instant issuedAt = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        Instant expiresAt = issuedAt.plus(ACCESS_DURATION);
        if (session.expiresAt().isBefore(expiresAt)) {
            expiresAt = session.expiresAt();
        }
        if (!issuedAt.isBefore(expiresAt)) {
            throw new BadJwtException("The session has expired");
        }
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(session.accountId().toString())
                .id(UUID.randomUUID().toString())
                .claim("role", session.role().name())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(ALGORITHM).build(), claims))
                .getTokenValue();
        return new AccessToken(token, expiresAt);
    }

    @Override
    public Jwt decode(String token) {
        if (decoder == null) {
            throw new BadJwtException("Authentication is not configured");
        }
        return decoder.decode(token);
    }

    private OAuth2TokenValidator<Jwt> validator() {
        JwtTimestampValidator timestamp = new JwtTimestampValidator(Duration.ZERO);
        timestamp.setAllowEmptyExpiryClaim(false);
        timestamp.setClock(clock);
        return new DelegatingOAuth2TokenValidator<>(
                timestamp,
                new JwtIssuerValidator(issuer),
                new JwtClaimValidator<Object>("aud", value -> value instanceof List<?> aud && aud.contains(audience)),
                new JwtClaimValidator<Object>("iat", value -> value instanceof Instant iat && !iat.isAfter(clock.instant())),
                new JwtClaimValidator<Object>("exp", value -> value instanceof Instant exp && clock.instant().isBefore(exp)),
                new JwtClaimValidator<Object>("sub", JwtAccessTokens::isValidUuid),
                new JwtClaimValidator<Object>("jti", JwtAccessTokens::isValidUuid),
                new JwtClaimValidator<Object>("role", value -> value instanceof String role && VALID_ROLES.contains(role)),
                this::validateLifetime);
    }

    private OAuth2TokenValidatorResult validateLifetime(Jwt jwt) {
        Instant issued = jwt.getIssuedAt();
        Instant expires = jwt.getExpiresAt();
        if (issued == null || expires == null || !issued.isBefore(expires)
                || Duration.between(issued, expires).compareTo(ACCESS_DURATION) > 0) {
            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        }
        return OAuth2TokenValidatorResult.success();
    }

    private static boolean isValidUuid(Object value) {
        if (!(value instanceof String text)) {
            return false;
        }
        try {
            UUID.fromString(text);
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static SecretKey signingKey(String configuredSecret) {
        byte[] key;
        try {
            key = Base64.getDecoder().decode(configuredSecret);
        } catch (IllegalArgumentException failure) {
            throw new IllegalArgumentException("APP_JWT_SECRET must be Base64 encoded");
        }
        if (key.length < 32) {
            throw new IllegalArgumentException("APP_JWT_SECRET must contain at least 32 random bytes");
        }
        return new SecretKeySpec(key, "HmacSHA256");
    }

    public record AccessToken(String accessToken, Instant expiresAt) {
        @Override
        public String toString() {
            return "AccessToken[expiresAt=" + expiresAt + "]";
        }
    }
}
