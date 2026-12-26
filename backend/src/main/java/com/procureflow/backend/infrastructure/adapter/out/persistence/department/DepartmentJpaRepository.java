package com.procureflow.backend.infrastructure.adapter.out.persistence.department;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

interface DepartmentJpaRepository extends Repository<DepartmentJpaEntity, UUID> {

    Optional<DepartmentJpaEntity> findById(UUID id);
}
