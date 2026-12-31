package com.procureflow.backend.application.port.out;

public class UsernameAlreadyExists extends RuntimeException {

    public UsernameAlreadyExists(Throwable cause) {
        super("Username already exists", cause);
    }
}
