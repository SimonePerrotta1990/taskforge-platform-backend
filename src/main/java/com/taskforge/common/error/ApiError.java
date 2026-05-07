package com.taskforge.common.error;

import java.time.Instant;
import java.util.Map;

/**
 * Standard error response returned by the API.
 * This keeps error consistent across all endpoints.
 */

public record ApiError (
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors
){}
