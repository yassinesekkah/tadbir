package com.procureflow.backend.infrastructure.security;

import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.domain.model.UserAccount;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserAccountDetailsService implements UserDetailsService {

    private final UserAccountRepositoryPort accounts;

    public UserAccountDetailsService(UserAccountRepositoryPort accounts) {
        this.accounts = accounts;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return accounts.findByUsername(username)
                .map(AuthenticatedAccount::from)
                .orElseThrow(() -> new UsernameNotFoundException("User account not found"));
    }

    public record AuthenticatedAccount(
            UUID accountId,
            String username,
            String passwordHash,
            Role role,
            boolean active) implements UserDetails {

        static AuthenticatedAccount from(UserAccount account) {
            return new AuthenticatedAccount(
                    account.getId(), account.getUsername(), account.getPasswordHash(),
                    account.getRole(), account.isActive());
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
        }

        @Override
        public String getPassword() {
            return passwordHash;
        }

        @Override
        public String getUsername() {
            return username;
        }

        @Override
        public boolean isEnabled() {
            return active;
        }

        @Override
        public String toString() {
            return "AuthenticatedAccount[accountId=" + accountId + ", role=" + role + "]";
        }
    }
}
