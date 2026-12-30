package com.procureflow.backend.application.port.out;

import com.procureflow.backend.domain.model.AuthSession;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface AuthSessionRepositoryPort {

    void insert(AuthSession session);

    Optional<AuthSession> lock(UUID sessionId);

    Optional<SessionOwner> ownerOf(byte[] tokenHash);

    boolean consume(byte[] tokenHash, Instant usedAt);

    void insertRefresh(UUID sessionId, byte[] tokenHash, Instant issuedAt);

    void revoke(UUID sessionId, Instant now, String reason);

    void revokeAll(UUID accountId, Instant now, String reason);

    record SessionOwner(UUID accountId, UUID sessionId) {}
}
