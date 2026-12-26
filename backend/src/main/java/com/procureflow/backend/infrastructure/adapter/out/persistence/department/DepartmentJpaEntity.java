package com.procureflow.backend.infrastructure.adapter.out.persistence.department;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "departments")
class DepartmentJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, columnDefinition = "text")
    private String name;

    protected DepartmentJpaEntity() {
    }

    DepartmentJpaEntity(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    UUID getId() {
        return id;
    }

    String getName() {
        return name;
    }
}
