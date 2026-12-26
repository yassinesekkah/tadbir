package com.procureflow.backend.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class UserAccountTest {

    private static final UUID ACCOUNT_ID = UUID.randomUUID();
    private static final UUID DEPARTMENT_ID = UUID.randomUUID();
    private static final String USERNAME = "Account.Operator";
    private static final String FULL_NAME = "Account Operator";
    private static final String PASSWORD_HASH = "synthetic-hash-for-test";

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void preservesAccountIdentityAndStoredState(boolean active) {
        UserAccount account = new UserAccount(
                ACCOUNT_ID, DEPARTMENT_ID, USERNAME, FULL_NAME, Role.ADMIN, active, PASSWORD_HASH);

        assertEquals(ACCOUNT_ID, account.getId());
        assertEquals(DEPARTMENT_ID, account.getDepartmentId());
        assertEquals(USERNAME, account.getUsername());
        assertEquals(FULL_NAME, account.getFullName());
        assertEquals(Role.ADMIN, account.getRole());
        assertEquals(active, account.isActive());
        assertEquals(PASSWORD_HASH, account.getPasswordHash());
    }

    @Test
    void rejectsMissingAccountId() {
        assertThrows(IllegalArgumentException.class, () ->
                new UserAccount(null, DEPARTMENT_ID, USERNAME, FULL_NAME, Role.ADMIN, true, PASSWORD_HASH));
    }

    @Test
    void rejectsMissingDepartmentId() {
        assertThrows(IllegalArgumentException.class, () ->
                new UserAccount(ACCOUNT_ID, null, USERNAME, FULL_NAME, Role.ADMIN, true, PASSWORD_HASH));
    }

    @Test
    void rejectsMissingRole() {
        assertThrows(IllegalArgumentException.class, () ->
                new UserAccount(ACCOUNT_ID, DEPARTMENT_ID, USERNAME, FULL_NAME, null, true, PASSWORD_HASH));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" \t"})
    void rejectsMissingOrBlankUsername(String username) {
        assertThrows(IllegalArgumentException.class, () ->
                new UserAccount(ACCOUNT_ID, DEPARTMENT_ID, username, FULL_NAME, Role.ADMIN, true, PASSWORD_HASH));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" \t"})
    void rejectsMissingOrBlankFullName(String fullName) {
        assertThrows(IllegalArgumentException.class, () ->
                new UserAccount(ACCOUNT_ID, DEPARTMENT_ID, USERNAME, fullName, Role.ADMIN, true, PASSWORD_HASH));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" \t"})
    void rejectsMissingOrBlankPasswordHash(String passwordHash) {
        assertThrows(IllegalArgumentException.class, () ->
                new UserAccount(ACCOUNT_ID, DEPARTMENT_ID, USERNAME, FULL_NAME, Role.ADMIN, true, passwordHash));
    }

    @Test
    void excludesPasswordHashFromStringRepresentation() {
        UserAccount account = new UserAccount(
                ACCOUNT_ID, DEPARTMENT_ID, USERNAME, FULL_NAME, Role.ADMIN, true, PASSWORD_HASH);

        assertFalse(account.toString().contains(PASSWORD_HASH));
    }
}
