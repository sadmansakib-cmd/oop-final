package com.corporate.exception;

import java.time.Instant;
import java.util.Map;

/** Demonstrates: Encapsulated immutable error response record with static factory helper. */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String errorCode,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
    public static ApiErrorResponse of(int status, String errorCode, String message, String path) {
        return new ApiErrorResponse(Instant.now(), status, errorCode, message, path, Map.of());
    }

    public static ApiErrorResponse withFields(
            int status, String errorCode, String message, String path, Map<String, String> fieldErrors) {
        return new ApiErrorResponse(Instant.now(), status, errorCode, message, path, fieldErrors);
    }
}
