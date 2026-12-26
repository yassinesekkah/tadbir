package com.procureflow.backend.domain.model;

import java.util.UUID;

public final class UserAccount {

    private final UUID id;
    private final UUID departmentId;
    private final String username;
    private final String fullName;
    private final Role role;
    private final boolean active;
    private final String passwordHash;

    public UserAccount(
            UUID id, UUID departmentId, String username, String fullName,
            Role role, boolean active, String passwordHash) {
        if (id == null) {
            throw new IllegalArgumentException("Account ID is required");
        }
        if (departmentId == null) {
            throw new IllegalArgumentException("Department ID is required");
        }
        if (role == null) {
            throw new IllegalArgumentException("Account role is required");
        }
        this.id = id;
        this.departmentId = departmentId;
        this.username = requireNonBlank(username, "Username is required");
        this.fullName = requireNonBlank(fullName, "Full name is required");
        this.role = role;
        this.active = active;
        this.passwordHash = requireNonBlank(passwordHash, "Password hash is required");
    }

    public UUID getId() {
        return id;
    }

    public UUID getDepartmentId() {
        return departmentId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
