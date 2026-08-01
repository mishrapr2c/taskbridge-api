package com.taskbridge.taskbridge_api.common.exception;

/**
 * Raised when a requester is not authorized to access or mutate a resource.
 */
public class UnauthorizedAccessException extends RuntimeException {

    /**
     * Creates an unauthorized access exception.
     *
     * @param message descriptive error message
     */
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
