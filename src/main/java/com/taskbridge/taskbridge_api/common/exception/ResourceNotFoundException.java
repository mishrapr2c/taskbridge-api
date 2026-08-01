package com.taskbridge.taskbridge_api.common.exception;

/**
 * Raised when a requested resource cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Creates a resource not found exception.
     *
     * @param message descriptive error message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
