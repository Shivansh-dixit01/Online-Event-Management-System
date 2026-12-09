package com.eventmanager.exception;

/**
 * Thrown when client input fails syntactic or domain validation.
 */
public class ValidationException extends AppException {
    public ValidationException(String message) {
        super(message, 400);
    }
}
