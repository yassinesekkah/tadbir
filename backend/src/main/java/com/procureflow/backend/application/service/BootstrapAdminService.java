package com.procureflow.backend.application.service;

import com.procureflow.backend.application.port.in.BootstrapAdminUseCase;
import com.procureflow.backend.application.port.out.DepartmentRepositoryPort;
import com.procureflow.backend.application.port.out.PasswordHasherPort;
import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.domain.model.Department;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.domain.model.UserAccount;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BootstrapAdminService implements BootstrapAdminUseCase {

    private final UserAccountRepositoryPort accounts;
    private final DepartmentRepositoryPort departments;
    private final PasswordHasherPort passwordHasher;

    public BootstrapAdminService(
            UserAccountRepositoryPort accounts,
            DepartmentRepositoryPort departments,
            PasswordHasherPort passwordHasher) {
        this.accounts = accounts;
        this.departments = departments;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAnyAccount() {
        return accounts.existsAny();
    }

    @Override
    @Transactional
    public boolean bootstrapInitialAdmin(
            String username, String fullName, String rawPassword, String departmentName) {
        if (accounts.existsAny()) {
            return false;
        }

        String passwordHash = passwordHasher.hash(rawPassword);
        Department department = new Department(UUID.randomUUID(), departmentName);
        UserAccount admin = new UserAccount(
                UUID.randomUUID(), department.getId(), username, fullName, Role.ADMIN, true, passwordHash);

        departments.insert(department);
        accounts.insert(admin);
        return true;
    }
}
