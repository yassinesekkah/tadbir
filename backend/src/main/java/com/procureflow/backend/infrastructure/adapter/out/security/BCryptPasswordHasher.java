package com.procureflow.backend.infrastructure.adapter.out.security;

import com.procureflow.backend.application.port.out.PasswordHasherPort;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordHasher implements PasswordHasherPort {

    private static final int BCRYPT_COST = 12;
    private static final int MAX_PASSWORD_UTF8_BYTES = 72;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(BCRYPT_COST);

    @Override
    public String hash(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_UTF8_BYTES) {
            throw new IllegalArgumentException("Password exceeds maximum length of 72 UTF-8 bytes");
        }
        return encoder.encode(rawPassword);
    }
}
