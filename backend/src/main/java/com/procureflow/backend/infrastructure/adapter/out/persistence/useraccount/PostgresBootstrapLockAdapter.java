package com.procureflow.backend.infrastructure.adapter.out.persistence.useraccount;

import com.procureflow.backend.application.port.out.BootstrapLockPort;
import jakarta.persistence.EntityManager;
import java.sql.Connection;
import java.sql.SQLException;
import org.hibernate.Session;
import org.postgresql.PGConnection;
import org.postgresql.jdbc.PreferQueryMode;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class PostgresBootstrapLockAdapter implements BootstrapLockPort {

    // Reserved for the initial ADMIN operation in this database ("PROCADMN").
    static final long LOCK_KEY = 0x50524f4341444d4eL;

    private final EntityManager entityManager;

    public PostgresBootstrapLockAdapter(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void acquire(int timeoutMillis) {
        // Use the connection that owns the EntityManager's transaction and future writes.
        entityManager.unwrap(Session.class).doWork(connection -> {
            verifyDatabaseLogging(connection);
            try (var timeout = connection.prepareStatement("select pg_catalog.set_config('lock_timeout', ?, true)")) {
                timeout.setString(1, timeoutMillis + "ms");
                timeout.execute();
            }
            try (var lock = connection.prepareStatement("select pg_catalog.pg_advisory_xact_lock(?)")) {
                lock.setLong(1, LOCK_KEY);
                lock.execute();
            } catch (SQLException exception) {
                if ("55P03".equals(exception.getSQLState())) {
                    throw new LockTimeoutException();
                }
                throw exception;
            }
        });
    }

    private void verifyDatabaseLogging(Connection connection) throws SQLException {
        if (connection.unwrap(PGConnection.class).getPreferQueryMode() == PreferQueryMode.SIMPLE) {
            throw new IllegalStateException("Bootstrap requires PostgreSQL bound parameters");
        }
        // A PostgreSQL error DETAIL may print a failing row, including the BCrypt hash.
        try (var statement = connection.createStatement();
             var settings = statement.executeQuery("""
                     select pg_catalog.current_setting('log_error_verbosity') = 'terse'
                        and pg_catalog.current_setting('log_parameter_max_length') = '0'
                        and pg_catalog.current_setting('log_parameter_max_length_on_error') = '0'
                     """)) {
            if (!settings.next() || !settings.getBoolean(1)) {
                throw new IllegalStateException("Bootstrap requires protected PostgreSQL logging");
            }
        }
    }
}
