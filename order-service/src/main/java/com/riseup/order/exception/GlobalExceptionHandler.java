package com.riseup.order.exception;

import com.riseup.backend.core.dto.ErrorResponse;
import com.riseup.backend.core.util.LogMasker;
import com.riseup.order.exception.ResourceConflictException;
import com.riseup.order.exception.ResourceNotFoundException;
import io.micrometer.tracing.Tracer;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {

    private final Tracer tracer;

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

    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, OptimisticLockException.class})
    public ResponseEntity<ErrorResponse> handleOptimisticLockConflict(Exception ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.CONFLICT, false);
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(
                        "OPTIMISTIC_LOCK_CONFLICT",
                        "The resource has been updated by another transaction. Please reload and try again.",
                        request.getRequestURI()
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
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

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.BAD_REQUEST, false);
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse.of("BAD_REQUEST", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.NOT_FOUND, false);
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.of("RESOURCE_NOT_FOUND", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<ErrorResponse> handleResourceConflict(ResourceConflictException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.CONFLICT, false);
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse.of("RESOURCE_ALREADY_EXISTS", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(org.springframework.security.access.AccessDeniedException ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.FORBIDDEN, false);
        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(ErrorResponse.of("FORBIDDEN", "Access denied: " + ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleFallback(Exception ex, HttpServletRequest request) {
        logException(ex, request, HttpStatus.INTERNAL_SERVER_ERROR, true);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.of("INTERNAL_SERVER_ERROR", "An unexpected error occurred", request.getRequestURI()));
    }
}
