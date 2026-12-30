package com.procureflow.backend.infrastructure.security;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class LoginRateLimiter {

    private static final int PER_ADDRESS = 30;
    private static final int PER_ACCOUNT = 10;
    private static final int MAX_TRACKED_KEYS = 10_000;

    private final Clock clock;
    private final Map<String, Integer> attempts = new HashMap<>();
    private Instant windowEnd = Instant.EPOCH;

    LoginRateLimiter(Clock clock) {
        this.clock = clock;
    }

    public synchronized boolean allow(String address, String username) {
        Instant now = clock.instant();
        if (!now.isBefore(windowEnd)) {
            attempts.clear();
            windowEnd = now.plusSeconds(60);
        }

        String addressKey = "address:" + address;
        String accountKey = "account:" + username;
        int addressCount = attempts.getOrDefault(addressKey, 0);
        int accountCount = attempts.getOrDefault(accountKey, 0);
        if (addressCount >= PER_ADDRESS || accountCount >= PER_ACCOUNT || attempts.size() >= MAX_TRACKED_KEYS) {
            return false;
        }
        attempts.put(addressKey, addressCount + 1);
        attempts.put(accountKey, accountCount + 1);
        return true;
    }
}
