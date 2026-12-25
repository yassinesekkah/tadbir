package com.procureflow.backend.application.port.in;

import java.util.UUID;

public interface BootstrapAdminUseCase {

    Result bootstrap(String username, String fullName, CharSequence password, DepartmentSelection department,
                     int lockTimeoutMillis);

    enum Result {
        CREATED,
        ACCOUNTS_EXIST,
        DEPARTMENT_NOT_FOUND
    }

    sealed interface DepartmentSelection permits ExistingDepartment, NewDepartment {
    }

    record ExistingDepartment(UUID id) implements DepartmentSelection {
    }

    record NewDepartment(String name) implements DepartmentSelection {
    }
}
