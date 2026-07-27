package com.riseup.notification.dto;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        Long id,
        String eventId,
        UUID userId,
        String channel,
        String priority,
        String recipient,
        String subject,
        String content,
        String status,
        Boolean readStatus,
        Instant createdAt
) {}
