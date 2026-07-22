package com.riseup.backend.audit.dto;

import java.time.Instant;

public record AuditTimelineResponse(
    Instant timestamp,
    String action,
    String description,
    String status
) {}
