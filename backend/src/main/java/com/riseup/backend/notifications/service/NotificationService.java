package com.riseup.backend.notifications.service;

import com.riseup.backend.core.constants.enums.NotificationType;
import com.riseup.backend.notifications.dto.response.NotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface NotificationService {
    NotificationResponse createNotification(UUID userId, String title, String message, NotificationType notificationType);
    Page<NotificationResponse> getNotifications(UUID userId, Pageable pageable);
    long getUnreadCount(UUID userId);
    void markAsRead(UUID userId, Long notificationId);
}
