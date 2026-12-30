package com.procureflow.backend.infrastructure.adapter.out.persistence.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
class RefreshTokenJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID sessionId;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] tokenHash;

    @Column(nullable = false)
    private Instant issuedAt;

    private Instant usedAt;

    protected RefreshTokenJpaEntity() {}

    RefreshTokenJpaEntity(UUID sessionId, byte[] tokenHash, Instant issuedAt) {
        this.id = UUID.randomUUID();
        this.sessionId = sessionId;
        this.tokenHash = tokenHash;
        this.issuedAt = issuedAt;
    }
}
