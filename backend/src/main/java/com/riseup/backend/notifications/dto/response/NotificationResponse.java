package com.riseup.backend.notifications.dto.response;

import com.riseup.backend.core.constants.enums.NotificationType;
import java.time.Instant;

public record NotificationResponse(
    Long notificationId,
    String title,
    String message,
    NotificationType notificationType,
    boolean isRead,
    Instant createdAt
) {}
