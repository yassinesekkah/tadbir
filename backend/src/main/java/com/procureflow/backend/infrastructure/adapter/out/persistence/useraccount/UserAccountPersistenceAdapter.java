package com.procureflow.backend.infrastructure.adapter.out.persistence.useraccount;

import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.application.port.out.UsernameAlreadyExists;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.domain.model.UserAccount;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class UserAccountPersistenceAdapter implements UserAccountRepositoryPort {
    // PostgreSQL advisory lock shared by the account profile and status operations.
    private static final long ADMINISTRATION_LOCK = 8_405_108L;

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
        try {
            entityManager.persist(new UserAccountJpaEntity(
                    account.getId(), account.getDepartmentId(), account.getUsername(), account.getFullName(),
                    account.getRole(), account.isActive(), account.getPasswordHash()));
            entityManager.flush();
        } catch (ConstraintViolationException failure) {
            throw translateConstraint(failure);
        }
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
    public List<UserAccount> findAll() {
        return entityManager.createQuery(
                "select account from UserAccountJpaEntity account order by account.username", UserAccountJpaEntity.class)
                .getResultList().stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void lockAdministration() {
        entityManager.createNativeQuery("""
                select 1 from pg_advisory_xact_lock(cast(:key as bigint))
                """)
                .setParameter("key", ADMINISTRATION_LOCK)
                .getSingleResult();
    }

    @Override
    public boolean hasOtherActiveAdmin(UUID accountId) {
        return !entityManager.createQuery("""
                select account.id from UserAccountJpaEntity account
                where account.active = true and account.role = :role and account.id <> :id
                """, UUID.class)
                .setParameter("role", Role.ADMIN)
                .setParameter("id", accountId)
                .setMaxResults(1)
                .getResultList().isEmpty();
    }

    @Override
    public boolean updateProfile(UserAccount profile) {
        try {
            return entityManager.createQuery("""
                    update UserAccountJpaEntity account
                    set account.username = :username, account.fullName = :fullName,
                        account.role = :role, account.departmentId = :departmentId
                    where account.id = :id
                    """)
                    .setParameter("id", profile.getId())
                    .setParameter("username", profile.getUsername())
                    .setParameter("fullName", profile.getFullName())
                    .setParameter("role", profile.getRole())
                    .setParameter("departmentId", profile.getDepartmentId())
                    .executeUpdate() == 1;
        } catch (ConstraintViolationException failure) {
            throw translateConstraint(failure);
        }
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean activate(UUID id) {
        return setActive(id, true);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean deactivate(UUID id) {
        return setActive(id, false);
    }

    private boolean setActive(UUID id, boolean active) {
        return entityManager.createQuery("update UserAccountJpaEntity account set account.active = :active where account.id = :id")
                .setParameter("id", id)
                .setParameter("active", active)
                .executeUpdate() == 1;
    }

    private static RuntimeException translateConstraint(ConstraintViolationException failure) {
        if ("uq_user_accounts_username".equals(failure.getConstraintName())) {
            return new UsernameAlreadyExists(failure);
        }
        return failure;
    }

    private UserAccount toDomain(UserAccountJpaEntity entity) {
        return new UserAccount(
                entity.getId(), entity.getDepartmentId(), entity.getUsername(), entity.getFullName(),
                entity.getRole(), entity.isActive(), entity.getPasswordHash());
    }
}
