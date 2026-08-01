package com.taskbridge.taskbridge_api.common.exception;

/**
 * Raised when a requester is not allowed to access a resource.
 */
public class ForbiddenException extends RuntimeException {

    /**
     * Creates a forbidden exception.
     *
     * @param message descriptive error message
     */
    public ForbiddenException(String message) {
        super(message);
    }
}
