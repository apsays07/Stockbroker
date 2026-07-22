package com.riseup.auth.dto.response;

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
