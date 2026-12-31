package com.procureflow.backend.application.port.out;

import com.procureflow.backend.domain.model.Department;
import java.util.List;

import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepositoryPort {

    Optional<Department> findById(UUID id);

    List<Department> findAll();

    void insert(Department department);

    boolean rename(Department department);
}
