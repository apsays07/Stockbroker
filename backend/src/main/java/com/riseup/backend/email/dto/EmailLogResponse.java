package com.riseup.backend.email.dto;

import java.time.Instant;

public record EmailLogResponse(
    Long id,
    String recipientEmail,
    String subject,
    String templateName,
    String emailType,
    String status,
    Long durationMs,
    int retryCount,
    String failureReason,
    Instant sentAt
) {}
