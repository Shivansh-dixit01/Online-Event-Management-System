package com.eventmanager.exception;

/**
 * Wraps low-level JDBC failures without exposing database credentials or SQL text to end users.
 */
public class DataAccessException extends AppException {
    public DataAccessException(String message, Throwable cause) {
        super(message, 500, cause);
    }
}
