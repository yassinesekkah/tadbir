package com.procureflow.backend.application.port.in;

import com.procureflow.backend.domain.model.Department;
import com.procureflow.backend.domain.model.Role;
import java.util.List;
import java.util.UUID;

public interface OrganizationAdministrationUseCase {

    List<Department> listDepartments();

    Department getDepartment(UUID id);

    Department createDepartment(String name);

    Department renameDepartment(UUID id, String name);

    List<AccountView> listAccounts();

    AccountView getAccount(UUID id);

    AccountView createAccount(AccountProfile profile, String password);

    void updateAccount(UUID id, AccountProfile profile);

    void activateAccount(UUID id);

    void deactivateAccount(UUID id);

    record AccountProfile(String username, String fullName, Role role, UUID departmentId) {}

    record AccountView(UUID id, String username, String fullName, Role role, UUID departmentId, boolean active) {}

    class LastActiveAdmin extends RuntimeException {}

    class NotFound extends RuntimeException {
        private final String code;

        public NotFound(String code) {
            super(code);
            this.code = code;
        }

        public String code() {
            return code;
        }
    }
}
