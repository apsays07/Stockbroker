package com.riseup.backend.notifications.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.constants.enums.NotificationType;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.notifications.domain.Notification;
import com.riseup.backend.notifications.dto.response.NotificationResponse;
import com.riseup.backend.notifications.repository.NotificationRepository;
import com.riseup.backend.marketdata.websocket.MarketWebSocketPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.retry.annotation.Retry;

import java.util.UUID;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final MarketWebSocketPublisher webSocketPublisher;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            MarketWebSocketPublisher webSocketPublisher) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.webSocketPublisher = webSocketPublisher;
    }

    @Override
    @CacheEvict(value = "notifications", key = "#userId", allEntries = true)
    @Bulkhead(name = "notificationBulkhead")
    @Retry(name = "notificationRetry")
    public NotificationResponse createNotification(UUID userId, String title, String message, NotificationType notificationType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .notificationType(notificationType)
                .isRead(false)
                .build();

        Notification saved = notificationRepository.save(notification);
        NotificationResponse response = mapToResponse(saved);

        // Push real-time WS update to user-specific channel
        webSocketPublisher.sendNotification(user.getEmail(), response);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "notifications", key = "#userId + ':' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public Page<NotificationResponse> getNotifications(UUID userId, Pageable pageable) {
        return notificationRepository.findByUser_IdOrderByCreatedAtDesc(userId, pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "notifications", key = "'unread-count:' + #userId")
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByUser_IdAndIsReadFalse(userId);
    }

    @Override
    @CacheEvict(value = "notifications", key = "#userId", allEntries = true)
    public void markAsRead(UUID userId, Long notificationId) {
        Notification notification = notificationRepository.findByIdAndUser_Id(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found or access denied"));
        
        // Prevent redundant database updates
        if (Boolean.TRUE.equals(notification.getIsRead())) {
            return;
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    private NotificationResponse mapToResponse(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getTitle(),
                n.getMessage(),
                n.getNotificationType(),
                n.getIsRead(),
                n.getCreatedAt()
        );
    }
}
