package com.procureflow.backend.infrastructure.adapter.out.persistence.auth;

import com.procureflow.backend.application.port.out.AuthSessionRepositoryPort;
import com.procureflow.backend.domain.model.AuthSession;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class AuthSessionPersistenceAdapter implements AuthSessionRepositoryPort {

    private final EntityManager entityManager;

    AuthSessionPersistenceAdapter(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public void insert(AuthSession session) {
        entityManager.persist(new AuthSessionJpaEntity(session));
        entityManager.flush();
    }

    @Override
    public Optional<AuthSession> lock(UUID sessionId) {
        return Optional.ofNullable(entityManager.find(AuthSessionJpaEntity.class, sessionId, LockModeType.PESSIMISTIC_WRITE))
                .map(AuthSessionJpaEntity::toDomain);
    }

    @Override
    public Optional<SessionOwner> ownerOf(byte[] tokenHash) {
        return entityManager.createQuery("""
                select session.accountId, session.id
                from AuthSessionJpaEntity session, RefreshTokenJpaEntity token
                where session.id = token.sessionId and token.tokenHash = :hash
                """, Object[].class)
                .setParameter("hash", tokenHash)
                .getResultList().stream()
                .map(row -> new SessionOwner((UUID) row[0], (UUID) row[1]))
                .findFirst();
    }

    @Override
    public boolean consume(byte[] tokenHash, Instant usedAt) {
        return entityManager.createQuery("""
                update RefreshTokenJpaEntity token
                set token.usedAt = case when token.issuedAt > :usedAt then token.issuedAt else :usedAt end
                where token.tokenHash = :hash and token.usedAt is null
                """)
                .setParameter("hash", tokenHash)
                .setParameter("usedAt", usedAt)
                .executeUpdate() == 1;
    }

    @Override
    public void insertRefresh(UUID sessionId, byte[] tokenHash, Instant issuedAt) {
        entityManager.persist(new RefreshTokenJpaEntity(sessionId, tokenHash, issuedAt));
    }

    @Override
    public void revoke(UUID sessionId, Instant now, String reason) {
        revokeBy("id", sessionId, now, reason);
    }

    @Override
    public void revokeAll(UUID accountId, Instant now, String reason) {
        revokeBy("accountId", accountId, now, reason);
    }

    private void revokeBy(String field, UUID id, Instant now, String reason) {
        entityManager.createQuery("""
                update AuthSessionJpaEntity session
                set session.revokedAt = :now, session.revocationReason = :reason
                where session.revokedAt is null and session.%s = :id
                """.formatted(field))
                .setParameter("now", now)
                .setParameter("reason", reason)
                .setParameter("id", id)
                .executeUpdate();
    }
}
