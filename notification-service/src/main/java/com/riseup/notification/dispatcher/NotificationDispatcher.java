package com.riseup.notification.dispatcher;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.NotificationRetry;
import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationPriority;
import com.riseup.notification.entity.enums.NotificationStatus;
import com.riseup.notification.provider.NotificationProvider;
import com.riseup.notification.repository.NotificationDeliveryRepository;
import com.riseup.notification.repository.NotificationRepository;
import com.riseup.notification.repository.NotificationRetryRepository;
import com.riseup.notification.template.TemplateEngineService;
import com.riseup.notification.util.NotificationHashCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class NotificationDispatcher {

    private static final Logger log = LoggerFactory.getLogger(NotificationDispatcher.class);

    private final PreferenceEvaluator preferenceEvaluator;
    private final ProviderResolver providerResolver;
    private final TemplateEngineService templateEngineService;
    private final NotificationRepository notificationRepository;
    private final NotificationDeliveryRepository deliveryRepository;
    private final NotificationRetryRepository retryRepository;
    private final StringRedisTemplate redisTemplate;

    public NotificationDispatcher(PreferenceEvaluator preferenceEvaluator, ProviderResolver providerResolver,
                                  TemplateEngineService templateEngineService, NotificationRepository notificationRepository,
                                  NotificationDeliveryRepository deliveryRepository, NotificationRetryRepository retryRepository,
                                  StringRedisTemplate redisTemplate) {
        this.preferenceEvaluator = preferenceEvaluator;
        this.providerResolver = providerResolver;
        this.templateEngineService = templateEngineService;
        this.notificationRepository = notificationRepository;
        this.deliveryRepository = deliveryRepository;
        this.retryRepository = retryRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public Notification dispatch(String tenantId, String eventId, UUID userId, String recipient,
                                 NotificationChannel channel, NotificationCategory category,
                                 NotificationPriority priority, String templateKey,
                                 Map<String, Object> variables) {
        
        if (!preferenceEvaluator.isNotificationAllowed(tenantId, userId, channel, category, priority)) {
            log.info("Notification preference evaluation suppressed dispatch for user {}", userId);
            Notification suppressed = Notification.builder()
                    .tenantId(tenantId)
                    .eventId(eventId)
                    .userId(userId)
                    .recipient(recipient)
                    .channel(channel)
                    .category(category)
                    .priority(priority)
                    .subject("Suppressed")
                    .content("Suppressed by user preference or quiet hours")
                    .notificationHash("N/A")
                    .status(NotificationStatus.DISCARDED_PREFERENCE)
                    .build();
            return notificationRepository.save(suppressed);
        }

        String subject = templateEngineService.renderSubject(templateKey, channel, variables);
        String content = templateEngineService.render(templateKey, channel, variables);

        String hash = NotificationHashCalculator.calculateHash(userId.toString(), channel.name(), subject, content);
        String redisKey = "dedup:notif:" + userId + ":" + hash;
        Boolean isNew = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", Duration.ofMinutes(5));
        if (Boolean.FALSE.equals(isNew)) {
            log.info("Duplicate notification suppressed within 5-min window for user {}", userId);
            Notification duplicate = Notification.builder()
                    .tenantId(tenantId)
                    .eventId(eventId)
                    .userId(userId)
                    .recipient(recipient)
                    .channel(channel)
                    .category(category)
                    .priority(priority)
                    .subject(subject)
                    .content(content)
                    .notificationHash(hash)
                    .status(NotificationStatus.SUPPRESSED_DEDUP)
                    .build();
            return notificationRepository.save(duplicate);
        }

        Long currentMax = notificationRepository.findMaxSequenceByUserId(userId);
        long nextSequence = (currentMax != null ? currentMax : 0L) + 1L;

        Notification notification = Notification.builder()
                .tenantId(tenantId)
                .eventId(eventId)
                .userId(userId)
                .recipient(recipient)
                .channel(channel)
                .category(category)
                .priority(priority)
                .subject(subject)
                .content(content)
                .notificationHash(hash)
                .notificationSequence(nextSequence)
                .status(NotificationStatus.DISPATCHING)
                .build();
        notification = notificationRepository.save(notification);

        Optional<NotificationProvider> providerOpt = providerResolver.resolve(channel);
        if (providerOpt.isEmpty()) {
            log.error("No notification provider resolved for channel {}", channel);
            notification.setStatus(NotificationStatus.FAILED_TERMINAL);
            return notificationRepository.save(notification);
        }

        NotificationProvider provider = providerOpt.get();
        NotificationDelivery delivery = provider.send(notification);
        deliveryRepository.save(delivery);

        if (delivery.getStatus() == NotificationStatus.DELIVERED) {
            notification.setStatus(NotificationStatus.DELIVERED);
            log.info("Successfully dispatched notification #{} via {}", notification.getId(), provider.getProviderName());
        } else {
            notification.setStatus(NotificationStatus.RETRYING);
            notification.setRetryCount(1);
            notification.setNextRetryAt(Instant.now().plusSeconds(60));
            
            NotificationRetry retry = NotificationRetry.builder()
                    .notificationId(notification.getId())
                    .retryCount(1)
                    .maxRetries(5)
                    .nextRetryAt(notification.getNextRetryAt())
                    .lastError(delivery.getErrorMessage())
                    .status(NotificationStatus.RETRYING)
                    .build();
            retryRepository.save(retry);
            log.warn("Transient delivery failure for notification #{}, scheduled for retry", notification.getId());
        }

        return notificationRepository.save(notification);
    }
}
