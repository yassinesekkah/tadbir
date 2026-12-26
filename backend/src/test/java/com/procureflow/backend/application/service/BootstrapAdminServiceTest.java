package com.procureflow.backend.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.procureflow.backend.application.port.out.DepartmentRepositoryPort;
import com.procureflow.backend.application.port.out.PasswordHasherPort;
import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.domain.model.Department;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.domain.model.UserAccount;
import com.procureflow.backend.infrastructure.adapter.out.security.BCryptPasswordHasher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BootstrapAdminServiceTest {

    private static final String HASHED_PASSWORD = "$2a$12$syntheticHashedValueForUnitTestOnly12345678901234567890";

    @Mock
    private UserAccountRepositoryPort accounts;

    @Mock
    private DepartmentRepositoryPort departments;

    @Mock
    private PasswordHasherPort passwordHasher;

    @InjectMocks
    private BootstrapAdminService service;

    @Test
    void shouldDelegateAccountExistenceCheck() {
        when(accounts.existsAny()).thenReturn(true);

        assertTrue(service.hasAnyAccount());
        verify(accounts).existsAny();
    }

    @Test
    void shouldCreateDepartmentAndActiveAdminWhenNoAccountExists() {
        when(accounts.existsAny()).thenReturn(false);
        when(passwordHasher.hash("Initial-Secret-2026!")).thenReturn(HASHED_PASSWORD);

        boolean created = service.bootstrapInitialAdmin(
                "admin.initial", "Initial Administrator", "Initial-Secret-2026!", "Administration");

        assertTrue(created);

        ArgumentCaptor<Department> departmentCaptor = ArgumentCaptor.forClass(Department.class);
        ArgumentCaptor<UserAccount> accountCaptor = ArgumentCaptor.forClass(UserAccount.class);
        verify(departments).insert(departmentCaptor.capture());
        verify(accounts).insert(accountCaptor.capture());

        Department createdDepartment = departmentCaptor.getValue();
        UserAccount createdAccount = accountCaptor.getValue();
        assertEquals("Administration", createdDepartment.getName());
        assertEquals(createdDepartment.getId(), createdAccount.getDepartmentId());
        assertEquals("admin.initial", createdAccount.getUsername());
        assertEquals("Initial Administrator", createdAccount.getFullName());
        assertEquals(Role.ADMIN, createdAccount.getRole());
        assertTrue(createdAccount.isActive());
        assertEquals(HASHED_PASSWORD, createdAccount.getPasswordHash());
    }

    @Test
    void shouldReturnFalseWithoutHashingOrInsertingWhenAccountAlreadyExists() {
        when(accounts.existsAny()).thenReturn(true);

        boolean created = service.bootstrapInitialAdmin(
                "admin.initial", "Initial Administrator", "Initial-Secret-2026!", "Administration");

        assertFalse(created);
        verify(accounts).existsAny();
        verify(accounts, never()).insert(any());
        verifyNoInteractions(departments, passwordHasher);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n"})
    void shouldRejectBlankPasswordWithoutInserting(String blankPassword) {
        when(accounts.existsAny()).thenReturn(false);
        BootstrapAdminService serviceWithRealHasher =
                new BootstrapAdminService(accounts, departments, new BCryptPasswordHasher());

        assertThrows(IllegalArgumentException.class, () -> serviceWithRealHasher.bootstrapInitialAdmin(
                "admin.initial", "Initial Administrator", blankPassword, "Administration"));

        verify(accounts, never()).insert(any());
        verifyNoInteractions(departments);
    }

    @Test
    void shouldRejectPasswordExceeding72Utf8BytesWithoutInserting() {
        when(accounts.existsAny()).thenReturn(false);
        BootstrapAdminService serviceWithRealHasher =
                new BootstrapAdminService(accounts, departments, new BCryptPasswordHasher());
        String tooLongPassword = "é".repeat(37);

        IllegalArgumentException failure = assertThrows(
                IllegalArgumentException.class,
                () -> serviceWithRealHasher.bootstrapInitialAdmin(
                        "admin.initial", "Initial Administrator", tooLongPassword, "Administration"));

        assertFalse(failure.getMessage().contains(tooLongPassword));
        verify(accounts, never()).insert(any());
        verifyNoInteractions(departments);
    }
}
