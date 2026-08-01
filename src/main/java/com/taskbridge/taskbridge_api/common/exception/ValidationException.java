package com.taskbridge.taskbridge_api.common.exception;

/**
 * Raised when a request fails validation rules.
 */
public class ValidationException extends RuntimeException {

    /**
     * Creates a validation exception.
     *
     * @param message descriptive error message
     */
    public ValidationException(String message) {
        super(message);
    }
}
