package com.procureflow.backend.application.service;

import com.procureflow.backend.application.port.in.BootstrapAdminUseCase;
import com.procureflow.backend.application.port.out.BootstrapLockPort;
import com.procureflow.backend.application.port.out.DepartmentRepositoryPort;
import com.procureflow.backend.application.port.out.PasswordHasherPort;
import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.domain.model.Department;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.domain.model.UserAccount;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BootstrapAdminService implements BootstrapAdminUseCase {

    private final BootstrapLockPort bootstrapLock;
    private final UserAccountRepositoryPort accounts;
    private final DepartmentRepositoryPort departments;
    private final PasswordHasherPort passwordHasher;

    public BootstrapAdminService(BootstrapLockPort bootstrapLock, UserAccountRepositoryPort accounts,
                                 DepartmentRepositoryPort departments, PasswordHasherPort passwordHasher) {
        this.bootstrapLock = bootstrapLock;
        this.accounts = accounts;
        this.departments = departments;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Result bootstrap(String username, String fullName, CharSequence password, DepartmentSelection selection,
                            int lockTimeoutMillis) {
        bootstrapLock.acquire(lockTimeoutMillis);
        // Take a fresh snapshot in a separate statement after any wait for the lock.
        if (accounts.existsAny()) {
            return Result.ACCOUNTS_EXIST;
        }

        UUID departmentId;
        if (selection instanceof ExistingDepartment existing) {
            departmentId = existing.id();
            if (departments.findById(departmentId).isEmpty()) {
                return Result.DEPARTMENT_NOT_FOUND;
            }
        } else {
            NewDepartment requested = (NewDepartment) selection;
            departmentId = UUID.randomUUID();
            departments.insert(new Department(departmentId, requested.name()));
        }

        String hash = passwordHasher.hash(password);
        accounts.insert(new UserAccount(UUID.randomUUID(), departmentId, username, fullName, Role.ADMIN, true, hash));
        return Result.CREATED;
    }
}
