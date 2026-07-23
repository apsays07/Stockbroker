package com.riseup.notification.service;

import com.riseup.notification.dto.NotificationDTO;
import com.riseup.notification.dto.NotificationRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    NotificationDTO sendNotification(NotificationRequest request);
    Page<NotificationDTO> getUserNotifications(UUID userId, Pageable pageable);
    List<NotificationDTO> getUnreadNotifications(UUID userId);
    NotificationDTO getNotificationById(Long id, UUID userId);
    NotificationDTO markAsRead(Long id, UUID userId);
    int markAllAsRead(UUID userId);
    void deleteNotification(Long id, UUID userId);
}
