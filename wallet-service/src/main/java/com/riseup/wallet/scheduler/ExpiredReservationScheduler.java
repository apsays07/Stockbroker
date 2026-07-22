package com.riseup.wallet.scheduler;

import com.riseup.wallet.entity.WalletReservation;
import com.riseup.wallet.repository.WalletReservationRepository;
import com.riseup.wallet.service.WalletService;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@Slf4j
public class ExpiredReservationScheduler {

    private final WalletReservationRepository walletReservationRepository;
    private final WalletService walletService;

    public ExpiredReservationScheduler(
            WalletReservationRepository walletReservationRepository,
            WalletService walletService) {
        this.walletReservationRepository = walletReservationRepository;
        this.walletService = walletService;
    }

    // Runs every 5 minutes to sweep expired reservations (older than 12 hours)
    @Scheduled(fixedDelay = 300000)
    @SchedulerLock(name = "ExpiredReservationScheduler_sweep", lockAtMostFor = "4m", lockAtLeastFor = "10s")
    public void sweepExpiredReservations() {
        log.info("ExpiredReservationScheduler: Checking for expired reservations...");
        Instant cutoffTime = Instant.now().minus(12, ChronoUnit.HOURS);
        List<WalletReservation> expired = walletReservationRepository.findByStatusAndCreatedAtBefore("RESERVED", cutoffTime);

        if (expired.isEmpty()) {
            return;
        }

        log.warn("ExpiredReservationScheduler: Found {} expired reservations to release.", expired.size());
        for (WalletReservation res : expired) {
            try {
                walletService.expireReservation(res.getOrderReference());
                log.info("ExpiredReservationScheduler: Successfully expired reservation for order: {}", res.getOrderReference());
            } catch (Exception ex) {
                log.error("ExpiredReservationScheduler: Failed to expire reservation for order: {}", res.getOrderReference(), ex);
            }
        }
    }
}
