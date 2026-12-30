package com.procureflow.backend.infrastructure.adapter.out.persistence.useraccount;

import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.domain.model.UserAccount;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class UserAccountPersistenceAdapter implements UserAccountRepositoryPort {

    private final UserAccountJpaRepository repository;
    private final EntityManager entityManager;

    UserAccountPersistenceAdapter(UserAccountJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsAny() {
        return repository.existsByIdIsNotNull();
    }

    @Override
    @Transactional
    public void insert(UserAccount account) {
        entityManager.persist(new UserAccountJpaEntity(
                account.getId(), account.getDepartmentId(), account.getUsername(), account.getFullName(),
                account.getRole(), account.isActive(), account.getPasswordHash()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAccount> findByUsername(String username) {
        return repository.findByUsername(username).map(this::toDomain);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<UserAccount> findByIdWithReadLock(UUID id) {
        return repository.findById(id).map(entity -> {
            // Reload even when a previous lookup already cached the account in the persistence context.
            entityManager.refresh(entity, LockModeType.PESSIMISTIC_READ);
            return toDomain(entity);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAccount> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean deactivate(UUID id) {
        return entityManager.createQuery("update UserAccountJpaEntity account set account.active = false where account.id = :id")
                .setParameter("id", id)
                .executeUpdate() == 1;
    }

    private UserAccount toDomain(UserAccountJpaEntity entity) {
        return new UserAccount(
                entity.getId(), entity.getDepartmentId(), entity.getUsername(), entity.getFullName(),
                entity.getRole(), entity.isActive(), entity.getPasswordHash());
    }
}
