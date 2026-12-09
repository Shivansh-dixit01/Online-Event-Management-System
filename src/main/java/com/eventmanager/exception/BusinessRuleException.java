package com.eventmanager.exception;

/**
 * Thrown when a domain invariant or state transition rule is violated.
 */
public class BusinessRuleException extends AppException {
    public BusinessRuleException(String message) {
        super(message, 409);
    }
}
