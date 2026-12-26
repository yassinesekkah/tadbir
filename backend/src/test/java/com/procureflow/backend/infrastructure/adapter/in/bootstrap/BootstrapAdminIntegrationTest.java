package com.procureflow.backend.infrastructure.adapter.in.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.procureflow.backend.application.port.in.BootstrapAdminUseCase;
import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@ActiveProfiles("dev")
@Testcontainers
class BootstrapAdminIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7-bookworm");

    private final BootstrapAdminUseCase bootstrapAdminUseCase;
    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordVerifier = new BCryptPasswordEncoder(12);

    @MockitoSpyBean
    private UserAccountRepositoryPort accounts;

    @Autowired
    BootstrapAdminIntegrationTest(
            BootstrapAdminUseCase bootstrapAdminUseCase,
            JdbcTemplate jdbcTemplate) {
        this.bootstrapAdminUseCase = bootstrapAdminUseCase;
        this.jdbcTemplate = jdbcTemplate;
    }

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void clearTables() {
        jdbcTemplate.update("delete from refresh_tokens");
        jdbcTemplate.update("delete from auth_sessions");
        jdbcTemplate.update("delete from user_accounts");
        jdbcTemplate.update("delete from departments");
    }

    @Test
    void shouldCreateInitialAdminAndDepartmentWithoutLoggingSecrets() {
        String rawPassword = "Initial-Admin-Secret-2026!";
        MockEnvironment environment = new MockEnvironment()
                .withProperty(BootstrapAdminRunner.ENV_ENABLED, "true")
                .withProperty(BootstrapAdminRunner.ENV_USERNAME, "admin.initial")
                .withProperty(BootstrapAdminRunner.ENV_FULL_NAME, "Initial Administrator")
                .withProperty(BootstrapAdminRunner.ENV_PASSWORD, rawPassword)
                .withProperty(BootstrapAdminRunner.ENV_DEPARTMENT_NAME, "Administration");

        Logger rootLogger = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        rootLogger.addAppender(appender);
        try {
            BootstrapAdminRunner runner = new BootstrapAdminRunner(environment, bootstrapAdminUseCase);

            runner.run(new DefaultApplicationArguments());

            assertEquals(1L, countRows("departments"));
            assertEquals(1L, countRows("user_accounts"));

            Map<String, Object> department = jdbcTemplate.queryForMap("select id, name from departments");
            Map<String, Object> account = jdbcTemplate.queryForMap(
                    "select department_id, username, full_name, role, active, password_hash from user_accounts");

            assertEquals("Administration", department.get("name"));
            assertEquals(department.get("id"), account.get("department_id"));
            assertEquals("admin.initial", account.get("username"));
            assertEquals("Initial Administrator", account.get("full_name"));
            assertEquals("ADMIN", account.get("role"));
            assertEquals(Boolean.TRUE, account.get("active"));

            String storedHash = (String) account.get("password_hash");
            assertTrue(storedHash.startsWith("$2a$12$") || storedHash.startsWith("$2b$12$"));
            assertTrue(passwordVerifier.matches(rawPassword, storedHash));

            String logs = appender.list.stream()
                    .map(ILoggingEvent::getFormattedMessage)
                    .collect(Collectors.joining("\n"));
            assertFalse(logs.contains(rawPassword));
            assertFalse(logs.contains(storedHash));
            assertFalse(logs.contains("$2a$"));
            assertFalse(logs.contains("$2b$"));
        } finally {
            rootLogger.detachAppender(appender);
        }
    }

    @Test
    void shouldLeaveDatabaseEmptyWhenBootstrapIsDisabledByDefault() {
        BootstrapAdminRunner runner = new BootstrapAdminRunner(new MockEnvironment(), bootstrapAdminUseCase);

        runner.run(new DefaultApplicationArguments());

        assertEquals(0L, countRows("departments"));
        assertEquals(0L, countRows("user_accounts"));
    }

    @Test
    void shouldSkipAndLeaveExistingInactiveAccountUntouchedWithoutReadingCredentials() {
        UUID departmentId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        jdbcTemplate.update("insert into departments (id, name) values (?, ?)", departmentId, "Procurement");
        jdbcTemplate.update("""
                insert into user_accounts (id, department_id, username, full_name, role, active, password_hash)
                values (?, ?, ?, ?, ?, ?, ?)
                """, accountId, departmentId, "inactive.buyer", "Inactive Buyer", "BUYER", false, "existing-hash");

        MockEnvironment environment = new MockEnvironment()
                .withProperty(BootstrapAdminRunner.ENV_ENABLED, "true");
        BootstrapAdminRunner runner = new BootstrapAdminRunner(environment, bootstrapAdminUseCase);

        runner.run(new DefaultApplicationArguments());

        assertEquals(1L, countRows("departments"));
        assertEquals(1L, countRows("user_accounts"));
        Map<String, Object> existingAccount = jdbcTemplate.queryForMap(
                "select id, department_id, username, full_name, role, active, password_hash from user_accounts");
        assertEquals(accountId, existingAccount.get("id"));
        assertEquals(departmentId, existingAccount.get("department_id"));
        assertEquals("inactive.buyer", existingAccount.get("username"));
        assertEquals("Inactive Buyer", existingAccount.get("full_name"));
        assertEquals("BUYER", existingAccount.get("role"));
        assertEquals(Boolean.FALSE, existingAccount.get("active"));
        assertEquals("existing-hash", existingAccount.get("password_hash"));
    }

    @Test
    void shouldRollBackDepartmentWhenAccountInsertFails() {
        doThrow(new RuntimeException("Simulated account insert failure"))
                .when(accounts).insert(any());

        MockEnvironment environment = new MockEnvironment()
                .withProperty(BootstrapAdminRunner.ENV_ENABLED, "true")
                .withProperty(BootstrapAdminRunner.ENV_USERNAME, "admin.rollback")
                .withProperty(BootstrapAdminRunner.ENV_FULL_NAME, "Rollback Admin")
                .withProperty(BootstrapAdminRunner.ENV_PASSWORD, "Initial-Admin-Secret-2026!")
                .withProperty(BootstrapAdminRunner.ENV_DEPARTMENT_NAME, "Rolled Back Department");
        BootstrapAdminRunner runner = new BootstrapAdminRunner(environment, bootstrapAdminUseCase);

        assertThrows(RuntimeException.class, () -> runner.run(new DefaultApplicationArguments()));

        assertEquals(0L, countRows("departments"));
        assertEquals(0L, countRows("user_accounts"));
    }

    private long countRows(String tableName) {
        Long count = jdbcTemplate.queryForObject("select count(*) from " + tableName, Long.class);
        return count != null ? count : 0L;
    }
}
