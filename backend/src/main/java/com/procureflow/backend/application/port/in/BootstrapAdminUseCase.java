package com.procureflow.backend.application.port.in;

public interface BootstrapAdminUseCase {

    boolean hasAnyAccount();

    boolean bootstrapInitialAdmin(String username, String fullName, String rawPassword, String departmentName);
}
