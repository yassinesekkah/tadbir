package com.procureflow.backend.domain.model;

import java.util.UUID;

public final class Department {

    private final UUID id;
    private final String name;

    public Department(UUID id, String name) {
        if (id == null) {
            throw new IllegalArgumentException("Department ID is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Department name is required");
        }
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
