package com.eventmanager.exception;

/**
 * Thrown when a requested entity does not exist or is inaccessible.
 */
public class ResourceNotFoundException extends AppException {
    public ResourceNotFoundException(String message) {
        super(message, 404);
    }
}
