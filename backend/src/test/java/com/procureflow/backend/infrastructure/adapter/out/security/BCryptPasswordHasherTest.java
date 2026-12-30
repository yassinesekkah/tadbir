package com.procureflow.backend.infrastructure.adapter.out.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class BCryptPasswordHasherTest {

    private final BCryptPasswordHasher hasher = new BCryptPasswordHasher();
    private final BCryptPasswordEncoder verifier = new BCryptPasswordEncoder(12);

    @Test
    void shouldHashValidPasswordWithCost12AndVerifyMatch() {
        String rawPassword = "Initial-Admin-Password-2026!";

        String hash = hasher.hash(rawPassword);

        assertTrue(hash.startsWith("$2a$12$") || hash.startsWith("$2b$12$"));
        assertNotEquals(rawPassword, hash);
        assertTrue(verifier.matches(rawPassword, hash));
        assertFalse(verifier.matches("wrong-password", hash));
    }

    @Test
    void shouldAcceptPasswordsUpTo72Utf8Bytes() {
        String maxAscii = "a".repeat(72);
        String maxMultiByte = "é".repeat(36);

        String asciiHash = hasher.hash(maxAscii);
        String multiByteHash = hasher.hash(maxMultiByte);

        assertTrue(verifier.matches(maxAscii, asciiHash));
        assertTrue(verifier.matches(maxMultiByte, multiByteHash));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t\r\n"})
    void shouldRejectNullOrBlankPassword(String invalidPassword) {
        assertThrows(IllegalArgumentException.class, () -> hasher.hash(invalidPassword));
    }

    @Test
    void shouldRejectPasswordsExceeding72Utf8BytesWithoutLeakingSecret() {
        String tooLongAscii = "a".repeat(73);
        String tooLongMultiByte = "é".repeat(37);

        IllegalArgumentException asciiError = assertThrows(
                IllegalArgumentException.class, () -> hasher.hash(tooLongAscii));
        IllegalArgumentException multiByteError = assertThrows(
                IllegalArgumentException.class, () -> hasher.hash(tooLongMultiByte));

        assertFalse(asciiError.getMessage().contains(tooLongAscii));
        assertFalse(multiByteError.getMessage().contains(tooLongMultiByte));
    }

    @Test
    void shouldMatchValidPasswordAndRejectWrongBlankNullOrOver72ByteInputs() {
        String prefix = "a".repeat(72);
        String hash = hasher.hash(prefix);

        assertTrue(hasher.matches(prefix, hash));
        assertFalse(hasher.matches("wrong-password", hash));
        assertFalse(hasher.matches(prefix + "x", hash));
        assertFalse(hasher.matches("é".repeat(37), hash));
        assertFalse(hasher.matches(null, hash));
        assertFalse(hasher.matches("   ", hash));
        assertFalse(hasher.matches(prefix, null));
    }
}
