package com.riseup.backend.audit.dto;

import java.time.Instant;

public record AuditFilterRequest(
    String email,
    String actionType,
    String entityType,
    String status,
    String ipAddress,
    String requestId,
    Instant startDate,
    Instant endDate
) {}
