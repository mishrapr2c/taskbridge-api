package com.taskbridge.taskbridge_api.common.exception;

import java.time.Instant;

/**
 * Standard error payload returned by the global exception handler.
 */
public class ApiErrorResponse {

    private Instant timestamp;
    private int status;
    private String error;
    private String message;

    /**
     * Creates an API error response.
     *
     * @param status HTTP status code
     * @param error error category
     * @param message human-readable message
     */
    public ApiErrorResponse(int status, String error, String message) {
        this.timestamp = Instant.now();
        this.status = status;
        this.error = error;
        this.message = message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }
}
