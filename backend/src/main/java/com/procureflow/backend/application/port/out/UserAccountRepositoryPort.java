package com.procureflow.backend.application.port.out;

import com.procureflow.backend.domain.model.UserAccount;
import java.util.List;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepositoryPort {

    boolean existsAny();

    void insert(UserAccount account);

    Optional<UserAccount> findByUsername(String username);

    Optional<UserAccount> findById(UUID id);

    List<UserAccount> findAll();

    boolean updateProfile(UserAccount profile);

    void lockAdministration();

    boolean hasOtherActiveAdmin(UUID accountId);

    boolean activate(UUID id);

    boolean deactivate(UUID id);

    /**
     * Reloads the account under a shared lock held until the caller's read-write transaction ends.
     */
    Optional<UserAccount> findByIdWithReadLock(UUID id);
}
