package com.procureflow.backend.infrastructure.adapter.out.persistence.auth;

import com.procureflow.backend.domain.model.AuthSession;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auth_sessions")
class AuthSessionJpaEntity {

    @Id
    UUID id;

    @Column(name = "user_account_id", nullable = false)
    UUID accountId;

    @Column(nullable = false)
    Instant createdAt;

    @Column(nullable = false)
    Instant expiresAt;

    Instant revokedAt;

    String revocationReason;

    protected AuthSessionJpaEntity() {}

    AuthSessionJpaEntity(AuthSession session) {
        this.id = session.id();
        this.accountId = session.accountId();
        this.createdAt = session.createdAt();
        this.expiresAt = session.expiresAt();
    }

    AuthSession toDomain() {
        return new AuthSession(id, accountId, createdAt, expiresAt, revokedAt);
    }
}
