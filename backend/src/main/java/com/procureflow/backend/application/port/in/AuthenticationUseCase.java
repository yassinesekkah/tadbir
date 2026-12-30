package com.procureflow.backend.application.port.in;

import com.procureflow.backend.domain.model.Role;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface AuthenticationUseCase {

    Optional<SessionGrant> openSession(UUID accountId);

    Optional<SessionGrant> refresh(String refreshToken);

    void logout(String refreshToken);

    Optional<Actor> findActiveActor(UUID accountId);

    record SessionGrant(UUID accountId, Role role, Instant expiresAt, String refreshToken) {
        @Override
        public String toString() {
            return "SessionGrant[accountId=" + accountId + ", role=" + role + ", expiresAt=" + expiresAt + "]";
        }
    }

    record Actor(UUID id, String username, String fullName, Role role, UUID departmentId) {}
}
