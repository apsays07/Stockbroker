package com.riseup.backend.audit.dto;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(
    Long id,
    UUID userId,
    String userEmail,
    String actionType,
    String details,
    String description,
    String ipAddress,
    String browser,
    String operatingSystem,
    String deviceName,
    String requestId,
    String endpoint,
    String httpMethod,
    Long executionTimeMs,
    String executionCategory,
    String entityType,
    String entityId,
    String oldValue,
    String newValue,
    String status,
    String failureReason,
    Integer httpStatus,
    String module,
    Instant createdAt
) {}
