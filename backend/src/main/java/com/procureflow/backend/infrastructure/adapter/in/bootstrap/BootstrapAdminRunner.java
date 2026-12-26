package com.procureflow.backend.infrastructure.adapter.in.bootstrap;

import com.procureflow.backend.application.port.in.BootstrapAdminUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class BootstrapAdminRunner implements ApplicationRunner {

    static final String ENV_ENABLED = "APP_BOOTSTRAP_ENABLED";
    static final String ENV_USERNAME = "APP_BOOTSTRAP_ADMIN_USERNAME";
    static final String ENV_FULL_NAME = "APP_BOOTSTRAP_ADMIN_FULL_NAME";
    static final String ENV_PASSWORD = "APP_BOOTSTRAP_ADMIN_PASSWORD";
    static final String ENV_DEPARTMENT_NAME = "APP_BOOTSTRAP_ADMIN_DEPARTMENT_NAME";

    private static final String PROP_ENABLED = "app.bootstrap.enabled";
    private static final String PROP_USERNAME = "app.bootstrap.admin.username";
    private static final String PROP_FULL_NAME = "app.bootstrap.admin.full-name";
    private static final String PROP_PASSWORD = "app.bootstrap.admin.password";
    private static final String PROP_DEPARTMENT_NAME = "app.bootstrap.admin.department-name";

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminRunner.class);

    private final Environment environment;
    private final BootstrapAdminUseCase bootstrapAdminUseCase;

    public BootstrapAdminRunner(Environment environment, BootstrapAdminUseCase bootstrapAdminUseCase) {
        this.environment = environment;
        this.bootstrapAdminUseCase = bootstrapAdminUseCase;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!isBootstrapEnabled()) {
            return;
        }
        if (bootstrapAdminUseCase.hasAnyAccount()) {
            log.info("Admin bootstrap skipped because at least one user account already exists.");
            return;
        }

        String username = readRequired(ENV_USERNAME, PROP_USERNAME);
        String fullName = readRequired(ENV_FULL_NAME, PROP_FULL_NAME);
        String rawPassword = readRequired(ENV_PASSWORD, PROP_PASSWORD);
        String departmentName = readRequired(ENV_DEPARTMENT_NAME, PROP_DEPARTMENT_NAME);

        boolean created = bootstrapAdminUseCase.bootstrapInitialAdmin(
                username, fullName, rawPassword, departmentName);
        if (created) {
            log.info("Initial ADMIN account created. Disable {} and remove bootstrap secrets.", ENV_ENABLED);
        } else {
            log.info("Admin bootstrap skipped because at least one user account already exists.");
        }
    }

    private boolean isBootstrapEnabled() {
        String value = readSetting(ENV_ENABLED, PROP_ENABLED);
        return value != null && "true".equalsIgnoreCase(value.trim());
    }

    private String readRequired(String envName, String propertyName) {
        String value = readSetting(envName, propertyName);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required bootstrap environment variable: " + envName);
        }
        return value;
    }

    private String readSetting(String envName, String propertyName) {
        String value = environment.getProperty(envName);
        return value != null ? value : environment.getProperty(propertyName);
    }
}
