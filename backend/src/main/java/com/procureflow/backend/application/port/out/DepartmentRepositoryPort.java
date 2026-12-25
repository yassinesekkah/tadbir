package com.procureflow.backend.application.port.out;

import com.procureflow.backend.domain.model.Department;

import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepositoryPort {

    Optional<Department> findById(UUID id);

    void insert(Department department);
}
