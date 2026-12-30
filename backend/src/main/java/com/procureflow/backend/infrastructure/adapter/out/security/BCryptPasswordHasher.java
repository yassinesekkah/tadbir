package com.procureflow.backend.infrastructure.adapter.out.security;

import com.procureflow.backend.application.port.out.PasswordHasherPort;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordHasher implements PasswordHasherPort, PasswordEncoder {

    private static final int BCRYPT_COST = 12;
    private static final int MAX_PASSWORD_UTF8_BYTES = 72;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(BCRYPT_COST);

    @Override
    public String hash(String rawPassword) {
        return encode(rawPassword);
    }

    @Override
    public String encode(CharSequence rawPassword) {
        String value = rawPassword == null ? null : rawPassword.toString();
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        if (value.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_UTF8_BYTES) {
            throw new IllegalArgumentException("Password exceeds maximum length of 72 UTF-8 bytes");
        }
        return encoder.encode(value);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        String value = rawPassword.toString();
        if (value.isBlank() || value.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_UTF8_BYTES) {
            return false;
        }
        return encoder.matches(value, encodedPassword);
    }
}
