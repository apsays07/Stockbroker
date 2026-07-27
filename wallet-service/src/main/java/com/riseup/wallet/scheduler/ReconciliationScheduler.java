package com.riseup.wallet.scheduler;

import com.riseup.wallet.entity.Wallet;
import com.riseup.wallet.repository.WalletRepository;
import com.riseup.wallet.service.WalletService;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@Slf4j
public class ReconciliationScheduler {

    private final WalletRepository walletRepository;
    private final WalletService walletService;

    // Reconciliation Audit Fields
    private double lastSuccessTimestamp = 0;
    private double lastDurationMs = 0;
    private double lastCheckedCount = 0;
    private double lastMismatchCount = 0;

    public ReconciliationScheduler(
            WalletRepository walletRepository,
            WalletService walletService,
            MeterRegistry meterRegistry) {
        this.walletRepository = walletRepository;
        this.walletService = walletService;

        // Register custom Prometheus Gauges
        Gauge.builder("wallet_reconciliation_last_success_timestamp_seconds", () -> lastSuccessTimestamp)
                .description("Unix timestamp of the last successful reconciliation run")
                .register(meterRegistry);

        Gauge.builder("wallet_reconciliation_duration_seconds", () -> lastDurationMs / 1000.0)
                .description("Duration of the last reconciliation run in seconds")
                .register(meterRegistry);

        Gauge.builder("wallet_reconciliation_checked_wallets_total", () -> lastCheckedCount)
                .description("Total number of wallets checked in the last reconciliation run")
                .register(meterRegistry);

        Gauge.builder("wallet_reconciliation_mismatches_total", () -> lastMismatchCount)
                .description("Total number of reconciliation drift mismatches detected in the last run")
                .register(meterRegistry);
    }

    // Runs once every hour to reconcile ledger entries with wallet balances
    @Scheduled(cron = "${app.reconciliation.interval-cron:0 0 * * * ?}")
    @SchedulerLock(name = "ReconciliationScheduler_audit", lockAtMostFor = "55m", lockAtLeastFor = "30s")
    public void runReconciliationAudit() {
        log.info("ReconciliationScheduler: Starting ledger reconciliation audit...");
        long startTime = System.currentTimeMillis();
        List<Wallet> wallets = walletRepository.findAll();
        
        double checked = 0;
        double mismatches = 0;

        for (Wallet wallet : wallets) {
            try {
                walletService.verifyLedgerConsistency(wallet.getUser().getId());
                checked++;
            } catch (Exception ex) {
                log.error("BUSINESS_ALERT: Reconciliation check failed on wallet ID: {} for user: {}", 
                        wallet.getId(), wallet.getUser().getId(), ex);
                mismatches++;
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        
        // Update metric values
        this.lastCheckedCount = checked;
        this.lastMismatchCount = mismatches;
        this.lastDurationMs = duration;
        this.lastSuccessTimestamp = Instant.now().getEpochSecond();

        log.info("ReconciliationScheduler: Audit finished. Checked={}, Mismatches={}, DurationMs={}", 
                checked, mismatches, duration);
    }
}
