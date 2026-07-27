package com.riseup.backend.core.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

@Schema(description = "Standard API error response wrapper")
public record ErrorResponse(
    @Schema(example = "false", description = "Indicates request status, always false for errors")
    boolean success,

    @Schema(example = "VALIDATION_FAILED", description = "Machine-readable error code")
    String error,

    @Schema(example = "Invalid input parameters", description = "Human-readable description of the error")
    String message,

    @Schema(description = "List of field-specific validation errors, if applicable")
    List<ValidationError> validationErrors,

    @Schema(example = "/api/orders", description = "Request URL path that triggered the error")
    String path,

    @Schema(example = "2026-06-25T02:29:23Z", description = "ISO-8601 formatted timestamp of the error")
    String timestamp
) {
    @Schema(description = "Details about a field validation error")
    public record ValidationError(
        @Schema(example = "quantity")
        String field,
        @Schema(example = "Quantity must be greater than zero")
        String message
    ) {}

    public static ErrorResponse of(String error, String message, String path) {
        return new ErrorResponse(false, error, message, null, path, Instant.now().toString());
    }

    public static ErrorResponse of(String error, String message, List<ValidationError> validationErrors, String path) {
        return new ErrorResponse(false, error, message, validationErrors, path, Instant.now().toString());
    }
}
