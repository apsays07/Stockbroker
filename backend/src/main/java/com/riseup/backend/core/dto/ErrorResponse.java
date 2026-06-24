package com.riseup.backend.core.dto;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
    boolean success,
    String error,
    String message,
    List<ValidationError> validationErrors,
    String path,
    String timestamp
) {
    public record ValidationError(String field, String message) {}

    public static ErrorResponse of(String error, String message, String path) {
        return new ErrorResponse(false, error, message, null, path, Instant.now().toString());
    }

    public static ErrorResponse of(String error, String message, List<ValidationError> validationErrors, String path) {
        return new ErrorResponse(false, error, message, validationErrors, path, Instant.now().toString());
    }
}
