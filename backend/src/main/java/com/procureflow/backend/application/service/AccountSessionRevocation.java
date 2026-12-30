package com.procureflow.backend.application.service;

import com.procureflow.backend.application.port.out.AuthSessionRepositoryPort;
import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Internal boundary for the account deactivation operation. */
@Service
public class AccountSessionRevocation {

    private final UserAccountRepositoryPort accounts;
    private final AuthSessionRepositoryPort sessions;
    private final Clock clock;

    public AccountSessionRevocation(UserAccountRepositoryPort accounts, AuthSessionRepositoryPort sessions, Clock clock) {
        this.accounts = accounts;
        this.sessions = sessions;
        this.clock = clock;
    }

    @Transactional
    public boolean deactivate(UUID accountId) {
        if (!accounts.deactivate(accountId)) {
            return false;
        }
        sessions.revokeAll(accountId, clock.instant(), "ACCOUNT_DISABLED");
        return true;
    }
}
