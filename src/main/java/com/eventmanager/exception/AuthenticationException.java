package com.eventmanager.exception;

/**
 * Thrown when credentials are invalid or a session is missing/expired.
 */
public class AuthenticationException extends AppException {
    public AuthenticationException(String message) {
        super(message, 401);
    }
}
