package com.riseup.notification.service.impl;

import com.riseup.backend.kafka.event.NotificationReadEvent;
import com.riseup.backend.kafka.event.NotificationSentEvent;
import com.riseup.notification.audit.NotificationAuditService;
import com.riseup.notification.dispatcher.NotificationDispatcher;
import com.riseup.notification.dto.NotificationDTO;
import com.riseup.notification.dto.NotificationRequest;
import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationPriority;
import com.riseup.notification.exception.NotificationNotFoundException;
import com.riseup.notification.mapper.NotificationMapper;
import com.riseup.notification.outbox.OutboxService;
import com.riseup.notification.repository.NotificationRepository;
import com.riseup.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationDispatcher notificationDispatcher;
    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final OutboxService outboxService;
    private final NotificationAuditService auditService;

    public NotificationServiceImpl(NotificationDispatcher notificationDispatcher,
                                   NotificationRepository notificationRepository,
                                   NotificationMapper notificationMapper,
                                   OutboxService outboxService,
                                   NotificationAuditService auditService) {
        this.notificationDispatcher = notificationDispatcher;
        this.notificationRepository = notificationRepository;
        this.notificationMapper = notificationMapper;
        this.outboxService = outboxService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public NotificationDTO sendNotification(NotificationRequest request) {
        NotificationChannel channel = NotificationChannel.valueOf(request.getChannel());
        NotificationCategory category = request.getCategory() != null ? NotificationCategory.valueOf(request.getCategory()) : NotificationCategory.GENERAL;
        NotificationPriority priority = request.getPriority() != null ? NotificationPriority.valueOf(request.getPriority()) : NotificationPriority.NORMAL;

        String recipient = request.getRecipient() != null ? request.getRecipient() : request.getUserId().toString();
        String templateKey = request.getTemplateKey() != null ? request.getTemplateKey() : "GENERAL_ALERT";

        Notification notification = notificationDispatcher.dispatch(
                "riseup-enterprise", null, request.getUserId(), recipient,
                channel, category, priority, templateKey, request.getVariables());

        NotificationSentEvent event = NotificationSentEvent.builder()
                .notificationId(notification.getId())
                .userId(notification.getUserId())
                .channel(notification.getChannel().name())
                .recipient(notification.getRecipient())
                .notificationType(category.name())
                .build();

        outboxService.saveEvent("Notification", notification.getId().toString(), "NotificationSentEvent", event);
        auditService.logAction("Notification", notification.getId().toString(), "SEND_NOTIFICATION", "system", "Dispatched notification via " + channel);

        return notificationMapper.toDTO(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDTO> getUserNotifications(UUID userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(notificationMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDTO> getUnreadNotifications(UUID userId) {
        return notificationRepository.findByUserIdAndReadStatusFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(notificationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationDTO getNotificationById(Long id, UUID userId) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException("Notification not found for id: " + id));

        if (!notification.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Access denied: notification does not belong to user");
        }
        return notificationMapper.toDTO(notification);
    }

    @Override
    @Transactional
    public NotificationDTO markAsRead(Long id, UUID userId) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException("Notification not found for id: " + id));

        if (!notification.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Access denied: notification does not belong to user");
        }

        notification.setReadStatus(true);
        notification.setReadAt(Instant.now());
        notification = notificationRepository.save(notification);

        NotificationReadEvent event = NotificationReadEvent.builder()
                .notificationId(notification.getId().toString())
                .userId(userId)
                .readAt(notification.getReadAt().toString())
                .notificationSequence(notification.getNotificationSequence())
                .build();
        outboxService.saveEvent("Notification", notification.getId().toString(), "NotificationReadEvent", event);

        return notificationMapper.toDTO(notification);
    }

    @Override
    @Transactional
    public int markAllAsRead(UUID userId) {
        int updated = notificationRepository.markAllAsReadForUser(userId, Instant.now());
        log.info("Marked {} notifications as read for user {}", updated, userId);
        return updated;
    }

    @Override
    @Transactional
    public void deleteNotification(Long id, UUID userId) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException("Notification not found for id: " + id));

        if (!notification.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Access denied: notification does not belong to user");
        }

        notificationRepository.delete(notification);
        auditService.logAction("Notification", id.toString(), "DELETE_NOTIFICATION", userId.toString(), "Deleted notification record");
    }
}
