package com.procureflow.backend.application.service;

import com.procureflow.backend.application.port.in.AuthenticationUseCase;
import com.procureflow.backend.application.port.out.AuthSessionRepositoryPort;
import com.procureflow.backend.application.port.out.AuthSessionRepositoryPort.SessionOwner;
import com.procureflow.backend.application.port.out.UserAccountRepositoryPort;
import com.procureflow.backend.domain.model.AuthSession;
import com.procureflow.backend.domain.model.Role;
import com.procureflow.backend.domain.model.UserAccount;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService implements AuthenticationUseCase {

    private final UserAccountRepositoryPort accounts;
    private final AuthSessionRepositoryPort sessions;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public AuthenticationService(UserAccountRepositoryPort accounts, AuthSessionRepositoryPort sessions, Clock clock) {
        this.accounts = accounts;
        this.sessions = sessions;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Optional<SessionGrant> openSession(UUID accountId) {
        Optional<UserAccount> account = accounts.findByIdWithReadLock(accountId)
                .filter(UserAccount::isActive);
        if (account.isEmpty()) {
            return Optional.empty();
        }
        UserAccount active = account.get();
        Instant now = now();
        AuthSession session = AuthSession.open(active.getId(), now);
        sessions.insert(session);
        return Optional.of(issueRefresh(session, active.getRole(), now));
    }

    @Override
    @Transactional
    public Optional<SessionGrant> refresh(String refreshToken) {
        if (!validRefreshFormat(refreshToken)) {
            return Optional.empty();
        }
        byte[] tokenHash = hash(refreshToken);
        Optional<SessionOwner> owner = sessions.ownerOf(tokenHash);
        if (owner.isEmpty()) {
            return Optional.empty();
        }
        SessionOwner known = owner.get();
        // Account before session is also the lock order used by account deactivation.
        Optional<UserAccount> account = accounts.findByIdWithReadLock(known.accountId())
                .filter(UserAccount::isActive);
        if (account.isEmpty()) {
            return Optional.empty();
        }
        Optional<AuthSession> found = sessions.lock(known.sessionId());
        Instant now = now();
        if (found.isEmpty() || !found.get().activeAt(now)) {
            return Optional.empty();
        }
        AuthSession session = found.get();
        if (!sessions.consume(tokenHash, now)) {
            sessions.revoke(session.id(), now, "REFRESH_REPLAY");
            // An empty result lets the transaction commit before the HTTP adapter refuses the request.
            return Optional.empty();
        }
        return Optional.of(issueRefresh(session, account.get().getRole(), now));
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        if (!validRefreshFormat(refreshToken)) {
            return;
        }
        sessions.ownerOf(hash(refreshToken))
                .flatMap(owner -> sessions.lock(owner.sessionId()))
                .ifPresent(session -> sessions.revoke(session.id(), now(), "LOGOUT"));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Actor> findActiveActor(UUID accountId) {
        return accounts.findById(accountId)
                .filter(UserAccount::isActive)
                .map(account -> new Actor(account.getId(), account.getUsername(), account.getFullName(),
                        account.getRole(), account.getDepartmentId()));
    }

    private SessionGrant issueRefresh(AuthSession session, Role role, Instant issuedAt) {
        byte[] entropy = new byte[32];
        random.nextBytes(entropy);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(entropy);
        sessions.insertRefresh(session.id(), hash(token), issuedAt);
        return new SessionGrant(session.accountId(), role, session.expiresAt(), token);
    }

    private Instant now() {
        return clock.instant().truncatedTo(ChronoUnit.SECONDS);
    }

    private static boolean validRefreshFormat(String token) {
        return token != null && token.length() == 43;
    }

    private static byte[] hash(String token) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException("SHA-256 is unavailable", failure);
        }
    }
}
