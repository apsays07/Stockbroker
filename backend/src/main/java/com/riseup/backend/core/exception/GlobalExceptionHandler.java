package com.riseup.backend.core.exception;

import com.riseup.backend.core.dto.ErrorResponse;
import com.riseup.backend.core.util.LogMasker;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

import io.micrometer.tracing.Tracer;
import org.springframework.beans.factory.annotation.Autowired;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    private final Tracer tracer;

    @Autowired
    public GlobalExceptionHandler(Tracer tracer) {
        this.tracer = tracer;
    }

    private void logException(Exception ex, HttpServletRequest request, HttpStatus status, boolean includeStackTrace) {
        String traceId = "none";
        if (tracer != null && tracer.currentSpan() != null) {
            traceId = tracer.currentSpan().context().traceId();
        } else {
            String mdcTraceId = org.slf4j.MDC.get("traceId");
            if (mdcTraceId != null) {
                traceId = mdcTraceId;
            }
        }
        
        String correlationId = org.slf4j.MDC.get("correlationId");
        if (correlationId == null) {
            correlationId = org.slf4j.MDC.get("requestId");
        }
        if (correlationId == null) {
            correlationId = "none";
        }

        String uri = LogMasker.mask(request.getRequestURI());
        String msg = String.format("Exception Type: %s, Trace ID: %s, Correlation ID: %s, URI: %s, Status: %s",
                ex.getClass().getName(), traceId, correlationId, uri, status);

        Throwable sanitizedEx = LogMasker.sanitizeThrowable(ex);

        if (includeStackTrace) {
            log.error(msg, sanitizedEx);
        } else {
            log.warn("{}. Message: {}", msg, sanitizedEx.getMessage());
        }
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Validation Error",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Validation Error Example",
                value = "{\"success\":false,\"error\":\"VALIDATION_FAILED\",\"message\":\"Invalid input parameters\",\"validationErrors\":[{\"field\":\"quantity\",\"message\":\"Quantity must be greater than zero\"}],\"path\":\"/api/orders\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.BAD_REQUEST, false);
        List<ErrorResponse.ValidationError> validationErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(err -> new ErrorResponse.ValidationError(err.getField(), err.getDefaultMessage()))
            .collect(Collectors.toList());

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.of("VALIDATION_FAILED", "Invalid input parameters", validationErrors, request.getRequestURI()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "401",
        description = "Invalid Credentials / Authentication Failed",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Invalid Credentials Example",
                value = "{\"success\":false,\"error\":\"INVALID_CREDENTIALS\",\"message\":\"Invalid email or password\",\"path\":\"/api/auth/login\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.UNAUTHORIZED, false);
        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(ErrorResponse.of("INVALID_CREDENTIALS", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(TokenExpiredException.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "401",
        description = "JWT Token Expired",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Token Expired Example",
                value = "{\"success\":false,\"error\":\"TOKEN_EXPIRED\",\"message\":\"JWT token has expired\",\"path\":\"/api/wallet\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleTokenExpired(TokenExpiredException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.UNAUTHORIZED, false);
        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(ErrorResponse.of("TOKEN_EXPIRED", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(TokenValidationException.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "401",
        description = "JWT Token Invalid",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Token Invalid Example",
                value = "{\"success\":false,\"error\":\"TOKEN_INVALID\",\"message\":\"JWT signature does not match\",\"path\":\"/api/wallet\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleTokenValidation(TokenValidationException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.UNAUTHORIZED, false);
        return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(ErrorResponse.of("TOKEN_INVALID", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Bad Request / Illegal Arguments",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Bad Request Example",
                value = "{\"success\":false,\"error\":\"BAD_REQUEST\",\"message\":\"Invalid transaction type\",\"path\":\"/api/orders\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.BAD_REQUEST, false);
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.of("BAD_REQUEST", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "404",
        description = "Resource Not Found",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Not Found Example",
                value = "{\"success\":false,\"error\":\"RESOURCE_NOT_FOUND\",\"message\":\"Stock symbol TCS not found\",\"path\":\"/api/stocks/TCS\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.NOT_FOUND, false);
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.of("RESOURCE_NOT_FOUND", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(ResourceConflictException.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "409",
        description = "Resource Conflict / Entity Already Exists",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Conflict Example",
                value = "{\"success\":false,\"error\":\"RESOURCE_ALREADY_EXISTS\",\"message\":\"Email is already in use\",\"path\":\"/api/auth/register\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleResourceConflict(ResourceConflictException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.CONFLICT, false);
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse.of("RESOURCE_ALREADY_EXISTS", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(AccountDisabledException.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "403",
        description = "Account Disabled or Suspended",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Account Disabled Example",
                value = "{\"success\":false,\"error\":\"ACCOUNT_DISABLED\",\"message\":\"Account is suspended or blocked\",\"path\":\"/api/orders\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleAccountDisabled(AccountDisabledException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.FORBIDDEN, false);
        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(ErrorResponse.of("ACCOUNT_DISABLED", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<ErrorResponse> handleEmailNotVerified(EmailNotVerifiedException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.FORBIDDEN, false);
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.of("EMAIL_NOT_VERIFIED", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(MobileNotVerifiedException.class)
    public ResponseEntity<ErrorResponse> handleMobileNotVerified(MobileNotVerifiedException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.FORBIDDEN, false);
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.of("MOBILE_NOT_VERIFIED", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ErrorResponse> handleRateLimitExceeded(RateLimitExceededException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.TOO_MANY_REQUESTS, false);
        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(ErrorResponse.of("TOO_MANY_REQUESTS", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "403",
        description = "Access Denied / Insufficient Privileges",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Access Denied Example",
                value = "{\"success\":false,\"error\":\"FORBIDDEN\",\"message\":\"Access denied: Access is denied\",\"path\":\"/api/admin/dashboard\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleAccessDenied(org.springframework.security.access.AccessDeniedException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.FORBIDDEN, false);
        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(ErrorResponse.of("FORBIDDEN", "Access denied: " + ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "500",
        description = "Internal Server Error / Uncaught Exception",
        content = @io.swagger.v3.oas.annotations.media.Content(
            mediaType = "application/json",
            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ErrorResponse.class),
            examples = @io.swagger.v3.oas.annotations.media.ExampleObject(
                name = "Internal Error Example",
                value = "{\"success\":false,\"error\":\"INTERNAL_SERVER_ERROR\",\"message\":\"An unexpected error occurred\",\"path\":\"/api/orders\",\"timestamp\":\"2026-06-25T02:29:23Z\"}"
            )
        )
    )
    public ResponseEntity<ErrorResponse> handleFallback(Exception ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.INTERNAL_SERVER_ERROR, true);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.of("INTERNAL_SERVER_ERROR", "An unexpected error occurred", request.getRequestURI()));
    }
}
