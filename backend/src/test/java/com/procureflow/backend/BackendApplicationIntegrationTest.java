package com.procureflow.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@ActiveProfiles("dev")
@Testcontainers
@Transactional
class BackendApplicationIntegrationTest {

    private static final OffsetDateTime CREATED_AT = OffsetDateTime.parse("2025-03-08T12:00:00-07:00");
    private static final OffsetDateTime EXPIRES_AT = CREATED_AT.plusHours(168);

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7-bookworm");

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    BackendApplicationIntegrationTest(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void contextLoads() {
        String database = jdbcTemplate.queryForObject("select current_database()", String.class);

        assertEquals(postgres.getDatabaseName(), database);
    }

    @Test
    void migratesAnEmptyDatabaseWithoutSeedingApplicationRows() {
        assertEquals(List.of("auth_sessions", "departments", "flyway_schema_history",
                "refresh_tokens", "user_accounts"), jdbcTemplate.queryForList("""
                select tablename from pg_tables where schemaname = 'public' order by tablename
                """, String.class));
        assertEquals(List.of("1", "2", "3"), jdbcTemplate.queryForList("""
                select version from flyway_schema_history where success order by installed_rank
                """, String.class));
        assertEquals(0L, jdbcTemplate.queryForObject("""
                select (select count(*) from departments)
                     + (select count(*) from user_accounts)
                     + (select count(*) from auth_sessions)
                     + (select count(*) from refresh_tokens)
                """, Long.class));
    }

    @Test
    void rejectsBlankDepartmentNames() {
        assertSqlState("23514", () -> jdbcTemplate.update(
                "insert into departments (id, name) values (?, ?)", UUID.randomUUID(), " \t"));
    }

    @Test
    void rejectsDuplicateUsernames() {
        UUID departmentId = insertDepartment();
        insertAccount(departmentId, "operator", "BUYER", true);

        assertSqlState("23505", () -> insertAccount(departmentId, "operator", "BUYER", false));
    }

    @Test
    void rejectsRolesOutsideV2() {
        UUID departmentId = insertDepartment();

        assertSqlState("23514", () -> insertAccount(departmentId, "operator", "OTHER", true));
    }

    @Test
    void permitsMultipleActiveManagersPerDepartment() {
        UUID departmentId = insertDepartment();
        insertAccount(departmentId, "active.manager", "MANAGER", true);
        insertAccount(departmentId, "inactive.manager", "MANAGER", false);
        insertAccount(insertDepartment(), "another.department.manager", "MANAGER", true);

        insertAccount(departmentId, "second.active.manager", "MANAGER", true);
        assertEquals(2L, jdbcTemplate.queryForObject("""
                select count(*) from user_accounts where department_id = ? and role = 'MANAGER' and active
                """, Long.class, departmentId));
    }

    @Test
    void requiresAnExistingDepartmentForAnAccount() {
        assertSqlState("23503", () -> insertAccount(UUID.randomUUID(), "operator", "BUYER", true));
    }

    @Test
    void requiresAnExistingAccountForASession() {
        assertSqlState("23503", () -> insertSession(UUID.randomUUID(), EXPIRES_AT));
    }

    @Test
    void requiresAnExistingSessionForARefreshToken() {
        assertSqlState("23503", () -> insertRefreshToken(UUID.randomUUID(), tokenHash((byte) 1), null));
    }

    @Test
    void preservesHistoricalReferencesWithoutCascadingDeletes() {
        UUID sessionId = insertSession(insertAccount(insertDepartment(), "operator", "BUYER", true), EXPIRES_AT);
        insertRefreshToken(sessionId, tokenHash((byte) 1), CREATED_AT.plusMinutes(1));

        assertSqlState("23503", () -> jdbcTemplate.update("delete from auth_sessions where id = ?", sessionId));
    }

    @Test
    void requires168ElapsedHoursEvenAcrossDaylightSavingTime() {
        jdbcTemplate.execute("set local time zone 'America/Denver'");
        UUID accountId = insertAccount(insertDepartment(), "operator", "BUYER", true);
        // Spring-forward occurs during this session. The same wall-clock time is only 167 hours later.
        insertSession(accountId, EXPIRES_AT);
        OffsetDateTime calendarExpiry = OffsetDateTime.parse("2025-03-15T12:00:00-06:00");

        assertSqlState("23514", () -> insertSession(accountId, calendarExpiry));
    }

    @Test
    void rejectsInfiniteSessionTimestamps() {
        UUID accountId = insertAccount(insertDepartment(), "operator", "BUYER", true);

        assertSqlState("23514", () -> jdbcTemplate.update("""
                insert into auth_sessions (id, user_account_id, created_at, expires_at)
                values (?, ?, 'infinity', 'infinity')
                """, UUID.randomUUID(), accountId));
    }

    @Test
    void requiresRevocationTimeAndReasonTogether() {
        UUID sessionId = insertSession(insertAccount(insertDepartment(), "operator", "BUYER", true), EXPIRES_AT);

        assertSqlState("23514", () -> jdbcTemplate.update(
                "update auth_sessions set revoked_at = ? where id = ?", CREATED_AT.plusHours(1), sessionId));
    }

    @Test
    void requiresA32ByteRefreshTokenHash() {
        UUID sessionId = insertSession(insertAccount(insertDepartment(), "operator", "BUYER", true), EXPIRES_AT);

        assertSqlState("23514", () -> insertRefreshToken(sessionId, new byte[31], null));
    }

    @Test
    void requiresUniqueTokenHashesAcrossSessions() {
        UUID accountId = insertAccount(insertDepartment(), "operator", "BUYER", true);
        UUID firstSessionId = insertSession(accountId, EXPIRES_AT);
        UUID secondSessionId = insertSession(accountId, EXPIRES_AT);
        byte[] hash = tokenHash((byte) 1);
        insertRefreshToken(firstSessionId, hash, CREATED_AT.plusMinutes(1));

        assertSqlState("23505", () -> insertRefreshToken(secondSessionId, hash, null));
    }

    @Test
    void rejectsConsumptionBeforeIssuance() {
        UUID sessionId = insertSession(insertAccount(insertDepartment(), "operator", "BUYER", true), EXPIRES_AT);

        assertSqlState("23514", () -> insertRefreshToken(sessionId, tokenHash((byte) 1), CREATED_AT.minusSeconds(1)));
    }

    @Test
    void permitsOneUnusedRefreshAndRetainsConsumedHashesDuringRotation() {
        UUID sessionId = insertSession(insertAccount(insertDepartment(), "operator", "BUYER", true), EXPIRES_AT);
        byte[] firstHash = tokenHash((byte) 1);
        insertRefreshToken(sessionId, firstHash, null);
        jdbcTemplate.update("update refresh_tokens set used_at = ? where token_hash = ?",
                CREATED_AT.plusMinutes(1), firstHash);
        insertRefreshToken(sessionId, tokenHash((byte) 2), null);

        assertEquals(1L, jdbcTemplate.queryForObject("""
                select count(*) from refresh_tokens where session_id = ? and used_at is not null and token_hash = ?
                """, Long.class, sessionId, firstHash));
        assertSqlState("23505", () -> insertRefreshToken(sessionId, tokenHash((byte) 3), null));
    }

    private UUID insertDepartment() {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("insert into departments (id, name) values (?, ?)", id, "Operations");
        return id;
    }

    private UUID insertAccount(UUID departmentId, String username, String role, boolean active) {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("""
                insert into user_accounts (id, department_id, username, full_name, role, active, password_hash)
                values (?, ?, ?, ?, ?, ?, ?)
                """, id, departmentId, username, "Test Operator", role, active, "synthetic-password-hash");
        return id;
    }

    private UUID insertSession(UUID accountId, OffsetDateTime expiresAt) {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("""
                insert into auth_sessions (id, user_account_id, created_at, expires_at)
                values (?, ?, ?, ?)
                """, id, accountId, CREATED_AT, expiresAt);
        return id;
    }

    private void insertRefreshToken(UUID sessionId, byte[] hash, OffsetDateTime usedAt) {
        jdbcTemplate.update("""
                insert into refresh_tokens (id, session_id, token_hash, issued_at, used_at)
                values (?, ?, ?, ?, ?)
                """, UUID.randomUUID(), sessionId, hash, CREATED_AT, usedAt);
    }

    private static byte[] tokenHash(byte marker) {
        byte[] hash = new byte[32];
        hash[0] = marker;
        return hash;
    }

    private static void assertSqlState(String expectedState, Runnable write) {
        DataIntegrityViolationException failure = assertThrows(DataIntegrityViolationException.class, write::run);
        SQLException sqlException = assertInstanceOf(SQLException.class, failure.getMostSpecificCause());
        assertEquals(expectedState, sqlException.getSQLState());
    }
}
