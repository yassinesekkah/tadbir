package com.procureflow.backend.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AuthSessionTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-01T08:00:00Z");

    @Test
    void openCreatesAnActiveSevenDaySession() {
        UUID accountId = UUID.randomUUID();

        AuthSession session = AuthSession.open(accountId, CREATED_AT);

        assertEquals(accountId, session.accountId());
        assertEquals(CREATED_AT, session.createdAt());
        assertEquals(CREATED_AT.plus(Duration.ofDays(7)), session.expiresAt());
        assertNull(session.revokedAt());
        assertTrue(session.activeAt(CREATED_AT));
        assertTrue(session.activeAt(CREATED_AT.plus(Duration.ofDays(7)).minusSeconds(1)));
        assertFalse(session.activeAt(CREATED_AT.minusSeconds(1)));
        assertFalse(session.activeAt(CREATED_AT.plus(Duration.ofDays(7))));
    }

    @Test
    void revokedSessionIsNoLongerActive() {
        AuthSession revoked = new AuthSession(
                UUID.randomUUID(), UUID.randomUUID(), CREATED_AT,
                CREATED_AT.plus(Duration.ofDays(7)), CREATED_AT.plusSeconds(60));

        assertFalse(revoked.activeAt(CREATED_AT.plusSeconds(30)));
        assertFalse(revoked.activeAt(CREATED_AT.plusSeconds(120)));
    }
}
