package com.procureflow.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.procureflow.backend.application.port.out.DepartmentRepositoryPort;
import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.domain.model.Department;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.domain.model.UserAccount;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import java.sql.SQLException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@ActiveProfiles("dev")
@Testcontainers
class S01PersistenceIntegrationTest {

    private static final String ORIGINAL_HASH = "synthetic-original-hash";
    private static final String REPLACEMENT_HASH = "synthetic-replacement-hash";

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7-bookworm");

    private final DepartmentRepositoryPort departments;
    private final UserAccountRepositoryPort accounts;
    private final EntityManager entityManager;
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate newTransaction;

    @Autowired
    S01PersistenceIntegrationTest(DepartmentRepositoryPort departments, UserAccountRepositoryPort accounts,
                                  EntityManager entityManager, JdbcTemplate jdbcTemplate,
                                  PlatformTransactionManager transactionManager) {
        this.departments = departments;
        this.accounts = accounts;
        this.entityManager = entityManager;
        this.jdbcTemplate = jdbcTemplate;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    @Transactional
    void roundTripsTheDepartmentByItsAssignedId() {
        UUID departmentId = UUID.randomUUID();
        assertTrue(departments.findById(departmentId).isEmpty());

        departments.insert(new Department(departmentId, "  Service Achats  "));
        entityManager.flush();
        entityManager.clear();

        Department loaded = departments.findById(departmentId).orElseThrow();
        assertEquals(departmentId, loaded.getId());
        assertEquals("  Service Achats  ", loaded.getName());
    }

    @Test
    @Transactional
    void roundTripsAnInactiveAccountAndCountsItForBootstrap() {
        assertFalse(accounts.existsAny());
        Department department = insertDepartment();
        UUID accountId = UUID.randomUUID();
        accounts.insert(new UserAccount(
                accountId, department.getId(), "Case.Sensitive", "Operator", Role.FINANCE, false, ORIGINAL_HASH));
        entityManager.flush();
        entityManager.clear();

        UserAccount loaded = accounts.findByUsername("Case.Sensitive").orElseThrow();
        assertEquals(accountId, loaded.getId());
        assertEquals(department.getId(), loaded.getDepartmentId());
        assertEquals("Case.Sensitive", loaded.getUsername());
        assertEquals("Operator", loaded.getFullName());
        assertEquals(Role.FINANCE, loaded.getRole());
        assertFalse(loaded.isActive());
        assertTrue(ORIGINAL_HASH.equals(loaded.getPasswordHash()));
        assertTrue(accounts.findByUsername("case.sensitive").isEmpty());
        assertTrue(accounts.findByUsername(" Case.Sensitive ").isEmpty());
        assertTrue(accounts.existsAny());
    }

    @Test
    void lockedReadReloadsAnAlreadyManagedAccountAndBlocksConcurrentWrites() {
        UUID departmentId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();

        newTransaction.executeWithoutResult(status -> {
            departments.insert(new Department(departmentId, "Operations"));
            entityManager.flush();
            accounts.insert(new UserAccount(
                    accountId, departmentId, "operator", "Operator", Role.ADMIN, true, ORIGINAL_HASH));
        });

        try {
            newTransaction.executeWithoutResult(status -> {
                assertTrue(accounts.findByUsername("operator").orElseThrow().isActive());
                newTransaction.executeWithoutResult(writerStatus ->
                        jdbcTemplate.update("update user_accounts set active = false, password_hash = ? where id = ?",
                                REPLACEMENT_HASH, accountId));

                UserAccount reloaded = accounts.findByIdWithReadLock(accountId).orElseThrow();
                assertFalse(reloaded.isActive());
                assertTrue(REPLACEMENT_HASH.equals(reloaded.getPasswordHash()));
                assertTrue(accounts.findByIdWithReadLock(UUID.randomUUID()).isEmpty());

                DataAccessException conflict = assertThrows(DataAccessException.class,
                        () -> newTransaction.executeWithoutResult(writerStatus -> jdbcTemplate.queryForObject(
                                "select id from user_accounts where id = ? for no key update nowait",
                                UUID.class, accountId)));
                SQLException sqlException = assertInstanceOf(SQLException.class, conflict.getMostSpecificCause());
                assertEquals("55P03", sqlException.getSQLState());
            });
        } finally {
            newTransaction.executeWithoutResult(status -> {
                jdbcTemplate.update("delete from user_accounts where id = ?", accountId);
                jdbcTemplate.update("delete from departments where id = ?", departmentId);
            });
        }
    }

    @Test
    void lockedReadRequiresAnExistingTransaction() {
        assertThrows(IllegalTransactionStateException.class,
                () -> accounts.findByIdWithReadLock(UUID.randomUUID()));
    }

    @Test
    @Transactional
    void insertingADepartmentCannotOverwriteAnExistingIdentity() {
        Department department = insertDepartment();
        entityManager.flush();
        entityManager.clear();

        assertThrows(PersistenceException.class, () -> {
            departments.insert(new Department(department.getId(), "Different department"));
            entityManager.flush();
        });
    }

    private Department insertDepartment() {
        Department department = new Department(UUID.randomUUID(), "Operations");
        departments.insert(department);
        return department;
    }
}
