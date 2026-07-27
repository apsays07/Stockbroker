package com.riseup.notification.scheduler;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationArchive;
import com.riseup.notification.repository.NotificationArchiveRepository;
import com.riseup.notification.repository.NotificationRepository;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class NotificationArchivalScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationArchivalScheduler.class);

    private final NotificationRepository notificationRepository;
    private final NotificationArchiveRepository archiveRepository;

    public NotificationArchivalScheduler(NotificationRepository notificationRepository, NotificationArchiveRepository archiveRepository) {
        this.notificationRepository = notificationRepository;
        this.archiveRepository = archiveRepository;
    }

    @Scheduled(cron = "0 0 2 * * ?") // Daily at 02:00 AM
    @SchedulerLock(name = "NotificationArchivalScheduler_archiveOld", lockAtLeastFor = "30s", lockAtMostFor = "10m")
    @Transactional
    public void archiveOld() {
        Instant cutoff = Instant.now().minus(90, ChronoUnit.DAYS);
        List<Notification> oldNotifications = notificationRepository.findByExpiresAtBefore(cutoff);
        if (oldNotifications.isEmpty()) return;

        log.info("Archiving {} notifications older than 90 days", oldNotifications.size());
        for (Notification n : oldNotifications) {
            String checksum = calculateChecksum(n.getContent());
            NotificationArchive archive = NotificationArchive.builder()
                    .notificationId(n.getId())
                    .userId(n.getUserId())
                    .channel(n.getChannel())
                    .category(n.getCategory())
                    .subject(n.getSubject())
                    .content(n.getContent())
                    .archivedAt(Instant.now())
                    .checksumSha256(checksum)
                    .build();
            archiveRepository.save(archive);
            notificationRepository.delete(n);
        }
    }

    private String calculateChecksum(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return "CHECKSUM-MOCK-HASH";
        }
    }
}
