package com.riseup.notification.scheduler;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.repository.NotificationRepository;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class NotificationCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationCleanupScheduler.class);

    private final NotificationRepository notificationRepository;

    public NotificationCleanupScheduler(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Scheduled(cron = "0 0 1 * * ?") // Daily at 01:00 AM
    @SchedulerLock(name = "NotificationCleanupScheduler_cleanupExpired", lockAtLeastFor = "30s", lockAtMostFor = "10m")
    @Transactional
    public void cleanupExpired() {
        List<Notification> expired = notificationRepository.findByExpiresAtBefore(Instant.now());
        if (!expired.isEmpty()) {
            log.info("Purging {} expired notifications", expired.size());
            notificationRepository.deleteAll(expired);
        }
    }
}
