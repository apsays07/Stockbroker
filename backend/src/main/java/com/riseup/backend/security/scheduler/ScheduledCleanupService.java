package com.riseup.backend.security.scheduler;

import com.riseup.backend.audit.service.AuditService;
import com.riseup.backend.email.service.EmailService;
import com.riseup.backend.email.repository.EmailVerificationRepository;
import com.riseup.backend.email.repository.EmailLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class ScheduledCleanupService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledCleanupService.class);
    private final AuditService auditService;
    private final EmailService emailService;
    private final EmailVerificationRepository emailVerificationRepository;
    private final EmailLogRepository emailLogRepository;

    public ScheduledCleanupService(
            AuditService auditService,
            EmailService emailService,
            EmailVerificationRepository emailVerificationRepository,
            EmailLogRepository emailLogRepository) {
        this.auditService = auditService;
        this.emailService = emailService;
        this.emailVerificationRepository = emailVerificationRepository;
        this.emailLogRepository = emailLogRepository;
    }

    @Scheduled(cron = "0 0 0 * * ?") // Runs daily at midnight
    public void cleanupOldAuditLogs() {
        log.info("Starting scheduled cleanup of old audit logs...");
        try {
            auditService.cleanupOldAuditLogs();
            log.info("Scheduled audit logs cleanup completed successfully.");
        } catch (Exception e) {
            log.error("Failed to execute scheduled audit logs cleanup", e);
        }
    }

    @Scheduled(cron = "0 0 0 * * ?") // Runs daily at midnight
    public void cleanupOldEmailAndOtps() {
        log.info("Starting scheduled cleanup of expired OTPs and old email logs...");
        try {
            emailVerificationRepository.deleteExpiredBefore(Instant.now());
            log.info("Expired OTP cleanup completed successfully.");
            
            Instant emailLogCutoff = Instant.now().minus(90, ChronoUnit.DAYS);
            emailLogRepository.deleteLogsBefore(emailLogCutoff);
            log.info("Old email logs cleanup completed successfully.");
        } catch (Exception e) {
            log.error("Failed to execute scheduled OTP and email log cleanup", e);
        }
    }

    @Scheduled(cron = "0 */5 * * * ?") // Runs every 5 minutes
    public void retryFailedEmails() {
        log.info("Starting scheduled retry of failed emails...");
        try {
            emailService.retryFailedEmails();
            log.info("Scheduled email retry completed successfully.");
        } catch (Exception e) {
            log.error("Failed to execute scheduled email retry", e);
        }
    }
}
