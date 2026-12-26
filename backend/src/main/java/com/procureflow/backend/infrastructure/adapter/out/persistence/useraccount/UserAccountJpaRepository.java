package com.procureflow.backend.infrastructure.adapter.out.persistence.useraccount;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

interface UserAccountJpaRepository extends Repository<UserAccountJpaEntity, UUID> {

    boolean existsByIdIsNotNull();

    Optional<UserAccountJpaEntity> findByUsername(String username);

    Optional<UserAccountJpaEntity> findById(UUID id);
}
