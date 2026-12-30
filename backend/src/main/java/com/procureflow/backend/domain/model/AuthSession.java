package com.procureflow.backend.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public record AuthSession(UUID id, UUID accountId, Instant createdAt, Instant expiresAt, Instant revokedAt) {

    public static AuthSession open(UUID accountId, Instant now) {
        return new AuthSession(UUID.randomUUID(), accountId, now, now.plus(Duration.ofDays(7)), null);
    }

    public boolean activeAt(Instant now) {
        return revokedAt == null && !now.isBefore(createdAt) && now.isBefore(expiresAt);
    }
}
