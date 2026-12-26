package com.procureflow.backend.infrastructure.adapter.out.persistence.department;

import com.procureflow.backend.application.port.out.DepartmentRepositoryPort;
import com.procureflow.backend.domain.model.Department;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class DepartmentPersistenceAdapter implements DepartmentRepositoryPort {

    private final DepartmentJpaRepository repository;
    private final EntityManager entityManager;

    DepartmentPersistenceAdapter(DepartmentJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Department> findById(UUID id) {
        return repository.findById(id)
                .map(entity -> new Department(entity.getId(), entity.getName()));
    }

    @Override
    @Transactional
    public void insert(Department department) {
        entityManager.persist(new DepartmentJpaEntity(department.getId(), department.getName()));
    }
}
