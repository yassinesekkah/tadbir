package com.procureflow.backend.application.service;

import com.procureflow.backend.application.port.in.OrganizationAdministrationUseCase;
import com.procureflow.backend.application.port.out.DepartmentRepositoryPort;
import com.procureflow.backend.application.port.out.PasswordHasherPort;
import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.domain.model.Department;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.domain.model.UserAccount;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@PreAuthorize("hasRole('ADMIN')")
@Transactional(readOnly = true)
public class OrganizationAdministrationService implements OrganizationAdministrationUseCase {

    private final DepartmentRepositoryPort departments;
    private final UserAccountRepositoryPort accounts;
    private final PasswordHasherPort passwords;
    private final AccountSessionRevocation revocation;

    public OrganizationAdministrationService(DepartmentRepositoryPort departments, UserAccountRepositoryPort accounts,
                                             PasswordHasherPort passwords, AccountSessionRevocation revocation) {
        this.departments = departments;
        this.accounts = accounts;
        this.passwords = passwords;
        this.revocation = revocation;
    }

    @Override
    public List<Department> listDepartments() {
        return departments.findAll();
    }

    @Override
    public Department getDepartment(UUID id) {
        return requireDepartment(id);
    }

    @Override
    @Transactional
    public Department createDepartment(String name) {
        Department department = new Department(UUID.randomUUID(), name);
        departments.insert(department);
        return department;
    }

    @Override
    @Transactional
    public Department renameDepartment(UUID id, String name) {
        Department renamed = new Department(id, name);
        if (!departments.rename(renamed)) {
            throw new NotFound("DEPARTMENT_NOT_FOUND");
        }
        return renamed;
    }

    @Override
    public List<AccountView> listAccounts() {
        return accounts.findAll().stream().map(OrganizationAdministrationService::view).toList();
    }

    @Override
    public AccountView getAccount(UUID id) {
        return view(requireAccount(id));
    }

    @Override
    @Transactional
    public AccountView createAccount(AccountProfile profile, String password) {
        requireDepartment(profile.departmentId());
        UserAccount account = new UserAccount(UUID.randomUUID(), profile.departmentId(), profile.username(),
                profile.fullName(), profile.role(), true, passwords.hash(password));
        accounts.insert(account);
        return view(account);
    }

    @Override
    @Transactional
    public void updateAccount(UUID id, AccountProfile profile) {
        accounts.lockAdministration();
        UserAccount current = requireAccount(id);
        if (profile.role() != Role.ADMIN) {
            ensureCanRemoveAdminAccess(current);
        }
        requireDepartment(profile.departmentId());
        UserAccount updated = new UserAccount(id, profile.departmentId(), profile.username(), profile.fullName(),
                profile.role(), current.isActive(), current.getPasswordHash());
        if (!accounts.updateProfile(updated)) {
            throw new NotFound("ACCOUNT_NOT_FOUND");
        }
    }

    @Override
    @Transactional
    public void activateAccount(UUID id) {
        accounts.lockAdministration();
        if (!accounts.activate(id)) {
            throw new NotFound("ACCOUNT_NOT_FOUND");
        }
    }

    @Override
    @Transactional
    public void deactivateAccount(UUID id) {
        accounts.lockAdministration();
        ensureCanRemoveAdminAccess(requireAccount(id));
        if (!revocation.deactivate(id)) {
            throw new NotFound("ACCOUNT_NOT_FOUND");
        }
    }

    private void ensureCanRemoveAdminAccess(UserAccount account) {
        if (account.isActive() && account.getRole() == Role.ADMIN && !accounts.hasOtherActiveAdmin(account.getId())) {
            throw new LastActiveAdmin();
        }
    }

    private Department requireDepartment(UUID id) {
        return departments.findById(id).orElseThrow(() -> new NotFound("DEPARTMENT_NOT_FOUND"));
    }

    private UserAccount requireAccount(UUID id) {
        return accounts.findById(id).orElseThrow(() -> new NotFound("ACCOUNT_NOT_FOUND"));
    }

    private static AccountView view(UserAccount account) {
        return new AccountView(account.getId(), account.getUsername(), account.getFullName(), account.getRole(),
                account.getDepartmentId(), account.isActive());
    }
}
