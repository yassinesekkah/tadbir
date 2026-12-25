package com.procureflow.backend.infrastructure.adapter.out.persistence.useraccount;

import com.procureflow.backend.domain.model.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "user_accounts")
class UserAccountJpaEntity {

    @Id
    private UUID id;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(nullable = false, columnDefinition = "text")
    private String username;

    @Column(name = "full_name", nullable = false, columnDefinition = "text")
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "text")
    private Role role;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "password_hash", nullable = false, columnDefinition = "text")
    private String passwordHash;

    protected UserAccountJpaEntity() {
    }

    UserAccountJpaEntity(UUID id, UUID departmentId, String username, String fullName,
                         Role role, boolean active, String passwordHash) {
        this.id = id;
        this.departmentId = departmentId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
        this.passwordHash = passwordHash;
    }

    UUID getId() {
        return id;
    }

    UUID getDepartmentId() {
        return departmentId;
    }

    String getUsername() {
        return username;
    }

    String getFullName() {
        return fullName;
    }

    Role getRole() {
        return role;
    }

    boolean isActive() {
        return active;
    }

    String getPasswordHash() {
        return passwordHash;
    }
}
