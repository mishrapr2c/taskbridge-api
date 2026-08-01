package com.taskbridge.taskbridge_api.common.exception;

/**
 * Raised when a business rule prevents the requested operation.
 */
public class BusinessRuleException extends RuntimeException {

    /**
     * Creates a business rule exception.
     *
     * @param message descriptive error message
     */
    public BusinessRuleException(String message) {
        super(message);
    }
}
