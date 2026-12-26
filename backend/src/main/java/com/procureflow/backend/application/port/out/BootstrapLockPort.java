package com.procureflow.backend.application.port.out;

public interface BootstrapLockPort {

    void acquire(int timeoutMillis);

    final class LockTimeoutException extends RuntimeException {
        public LockTimeoutException() {
            super("Bootstrap lock wait timed out");
        }
    }
}
