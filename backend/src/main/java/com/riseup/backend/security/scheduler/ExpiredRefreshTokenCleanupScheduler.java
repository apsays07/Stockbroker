package com.riseup.backend.security.scheduler;

import com.riseup.backend.auth.repository.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class ExpiredRefreshTokenCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExpiredRefreshTokenCleanupScheduler.class);
    private final RefreshTokenRepository refreshTokenRepository;

    public ExpiredRefreshTokenCleanupScheduler(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Scheduled(cron = "0 0 0 * * ?") // Runs daily at midnight
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Starting cleanup of expired refresh tokens...");
        try {
            refreshTokenRepository.deleteByExpiryDateBefore(Instant.now());
            log.info("Expired refresh tokens cleaned up successfully.");
        } catch (Exception e) {
            log.error("Failed to clean up expired refresh tokens", e);
        }
    }
}
