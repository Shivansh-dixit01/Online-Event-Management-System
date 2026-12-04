package com.eventmanager.config;

import com.eventmanager.exception.DataAccessException;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Explicit JDBC transaction manager handling auto-commit toggling, commit, rollback, and resource cleanup.
 */
public class JdbcTransactionManager implements TransactionManager {
    private final ConnectionProvider connectionProvider;

    public JdbcTransactionManager(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public <T> T executeInTransaction(TransactionCallback<T> callback) {
        Connection conn = null;
        boolean originalAutoCommit = true;
        try {
            conn = connectionProvider.getConnection();
            originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            T result = callback.doInTransaction(conn);
            conn.commit();
            return result;
        } catch (RuntimeException ex) {
            rollbackQuietly(conn);
            throw ex;
        } catch (SQLException ex) {
            rollbackQuietly(conn);
            throw new DataAccessException("Database transaction failed. Please try again.", ex);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                    // Ignore reset error prior to closing
                }
                try {
                    conn.close();
                } catch (SQLException ignored) {
                    // Ignore close error
                }
            }
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Keep original exception
            }
        }
    }
}
