package com.riseup.notification.scheduler;

import com.riseup.notification.dispatcher.ProviderResolver;
import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationDelivery;
import com.riseup.notification.entity.NotificationRetry;
import com.riseup.notification.entity.enums.NotificationStatus;
import com.riseup.notification.outbox.OutboxService;
import com.riseup.notification.provider.NotificationProvider;
import com.riseup.notification.repository.NotificationDeliveryRepository;
import com.riseup.notification.repository.NotificationRepository;
import com.riseup.notification.repository.NotificationRetryRepository;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class NotificationRetryScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationRetryScheduler.class);

    private final NotificationRetryRepository retryRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationDeliveryRepository deliveryRepository;
    private final ProviderResolver providerResolver;
    private final OutboxService outboxService;

    public NotificationRetryScheduler(NotificationRetryRepository retryRepository,
                                     NotificationRepository notificationRepository,
                                     NotificationDeliveryRepository deliveryRepository,
                                     ProviderResolver providerResolver,
                                     OutboxService outboxService) {
        this.retryRepository = retryRepository;
        this.notificationRepository = notificationRepository;
        this.deliveryRepository = deliveryRepository;
        this.providerResolver = providerResolver;
        this.outboxService = outboxService;
    }

    @Scheduled(fixedDelay = 30000)
    @SchedulerLock(name = "NotificationRetryScheduler_processRetries", lockAtLeastFor = "5s", lockAtMostFor = "25s")
    @Transactional
    public void processRetries() {
        List<NotificationRetry> pendingRetries = retryRepository.findByStatusAndNextRetryAtBefore(NotificationStatus.RETRYING, Instant.now());
        if (pendingRetries.isEmpty()) return;

        log.info("Processing {} pending notification retries", pendingRetries.size());
        for (NotificationRetry retryJob : pendingRetries) {
            Optional<Notification> notifOpt = notificationRepository.findById(retryJob.getNotificationId());
            if (notifOpt.isEmpty()) continue;

            Notification notification = notifOpt.get();
            if (retryJob.getRetryCount() >= retryJob.getMaxRetries()) {
                log.error("Notification #{} exceeded max retries ({}), transitioning to FAILED_TERMINAL and publishing to DLT",
                        notification.getId(), retryJob.getMaxRetries());
                notification.setStatus(NotificationStatus.FAILED_TERMINAL);
                retryJob.setStatus(NotificationStatus.FAILED_TERMINAL);
                notificationRepository.save(notification);
                retryRepository.save(retryJob);

                outboxService.saveEvent("Notification", notification.getId().toString(), "NotificationFailedEvent", notification);
                continue;
            }

            Optional<NotificationProvider> providerOpt = providerResolver.resolve(notification.getChannel());
            if (providerOpt.isEmpty()) continue;

            NotificationProvider provider = providerOpt.get();
            NotificationDelivery delivery = provider.send(notification);
            deliveryRepository.save(delivery);

            if (delivery.getStatus() == NotificationStatus.DELIVERED) {
                log.info("Retry successful for notification #{} via {}", notification.getId(), provider.getProviderName());
                notification.setStatus(NotificationStatus.DELIVERED);
                retryJob.setStatus(NotificationStatus.DELIVERED);
            } else {
                int nextAttempt = retryJob.getRetryCount() + 1;
                long backoffSeconds = (long) Math.pow(2, nextAttempt) * 60L;
                retryJob.setRetryCount(nextAttempt);
                retryJob.setNextRetryAt(Instant.now().plusSeconds(backoffSeconds));
                retryJob.setLastError(delivery.getErrorMessage());
                log.warn("Retry attempt {} failed for notification #{}, next retry in {} seconds",
                        nextAttempt, notification.getId(), backoffSeconds);
            }

            notificationRepository.save(notification);
            retryRepository.save(retryJob);
        }
    }
}
