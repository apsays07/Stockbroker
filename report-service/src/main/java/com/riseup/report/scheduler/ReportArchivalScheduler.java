package com.riseup.report.scheduler;

import com.riseup.report.archive.ReportArchivalService;
import com.riseup.report.entity.Report;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.repository.ReportRepository;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@Slf4j
public class ReportArchivalScheduler {

    private final ReportRepository reportRepository;
    private final ReportArchivalService archivalService;

    public ReportArchivalScheduler(ReportRepository reportRepository, ReportArchivalService archivalService) {
        this.reportRepository = reportRepository;
        this.archivalService = archivalService;
    }

    @Scheduled(cron = "0 0 2 * * ?") // Daily at 02:00 AM
    @SchedulerLock(name = "ReportArchivalScheduler_archiveExpiredReports", lockAtMostFor = "15m", lockAtLeastFor = "30s")
    public void archiveExpiredReports() {
        log.info("ReportArchivalScheduler: scanning for expired active reports to transition to Glacier...");
        List<Report> expired = reportRepository.findByStatusAndExpiresAtLessThanEqual(ReportJobStatus.COMPLETED, Instant.now());

        for (Report report : expired) {
            try {
                archivalService.archiveReport(report);
            } catch (Exception ex) {
                log.error("Failed to archive report id={}", report.getId(), ex);
            }
        }
    }
}
