package com.procureflow.backend.infrastructure.adapter.out.security;

import com.procureflow.backend.application.port.out.PasswordHasherPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordHasher implements PasswordHasherPort {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Override
    public String hash(CharSequence password) {
        return encoder.encode(password);
    }
}
