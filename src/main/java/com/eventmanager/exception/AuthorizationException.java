package com.eventmanager.exception;

/**
 * Thrown when an authenticated user attempts a role-restricted or unowned action.
 */
public class AuthorizationException extends AppException {
    public AuthorizationException(String message) {
        super(message, 403);
    }
}
