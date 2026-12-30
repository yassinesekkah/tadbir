package com.procureflow.backend.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.domain.model.UserAccount;
import com.procureflow.backend.infrastructure.security.UserAccountDetailsService.AuthenticatedAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class UserAccountDetailsServiceTest {

    private final UserAccountRepositoryPort accounts = mock(UserAccountRepositoryPort.class);
    private final UserAccountDetailsService service = new UserAccountDetailsService(accounts);

    @Test
    void loadsActiveAndInactiveAccountsWithoutExposingPasswordHashInToString() {
        UUID accountId = UUID.randomUUID();
        UserAccount active = new UserAccount(
                accountId, UUID.randomUUID(), "alice", "Alice", Role.FINANCE, true, "$2a$12$secret-hash");
        UserAccount inactive = new UserAccount(
                UUID.randomUUID(), UUID.randomUUID(), "bob", "Bob", Role.BUYER, false, "$2a$12$other-hash");
        when(accounts.findByUsername("alice")).thenReturn(Optional.of(active));
        when(accounts.findByUsername("bob")).thenReturn(Optional.of(inactive));

        AuthenticatedAccount loadedActive = (AuthenticatedAccount) service.loadUserByUsername("alice");
        assertEquals(accountId, loadedActive.accountId());
        assertEquals("alice", loadedActive.getUsername());
        assertEquals("$2a$12$secret-hash", loadedActive.getPassword());
        assertTrue(loadedActive.isEnabled());
        assertEquals(List.of("ROLE_FINANCE"),
                loadedActive.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
        assertFalse(loadedActive.toString().contains("$2a$12$secret-hash"));

        AuthenticatedAccount loadedInactive = (AuthenticatedAccount) service.loadUserByUsername("bob");
        assertFalse(loadedInactive.isEnabled());
    }

    @Test
    void throwsUsernameNotFoundExceptionWhenAccountDoesNotExist() {
        when(accounts.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("missing"));
    }
}
