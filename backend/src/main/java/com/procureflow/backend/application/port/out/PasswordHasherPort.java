package com.procureflow.backend.application.port.out;

public interface PasswordHasherPort {

    String hash(CharSequence password);
}
