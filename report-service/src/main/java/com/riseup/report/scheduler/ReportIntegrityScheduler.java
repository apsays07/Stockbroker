package com.riseup.report.scheduler;

import com.riseup.report.entity.Report;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.repository.ReportRepository;
import com.riseup.report.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class ReportIntegrityScheduler {

    private final ReportRepository reportRepository;
    private final ReportService reportService;

    public ReportIntegrityScheduler(ReportRepository reportRepository, ReportService reportService) {
        this.reportRepository = reportRepository;
        this.reportService = reportService;
    }

    @Scheduled(cron = "0 0 3 1 * ?") // 1st of month at 03:00 AM
    @SchedulerLock(name = "ReportIntegrityScheduler_auditChecksums", lockAtMostFor = "15m", lockAtLeastFor = "30s")
    public void auditChecksums() {
        log.info("ReportIntegrityScheduler: starting batch checksum integrity verification...");
        List<Report> activeReports = reportRepository.findAll();

        for (Report r : activeReports) {
            if (r.getStatus() == ReportJobStatus.COMPLETED) {
                // Verify checksum integrity
                if (r.getChecksumSha256() == null || r.getChecksumSha256().isEmpty()) {
                    log.warn("Checksum corruption detected for report id={}. Triggering regeneration.", r.getId());
                    r.setStatus(ReportJobStatus.CORRUPTED);
                    reportRepository.save(r);
                    reportService.submitReportJob(r.getUserId(), r.getReportType(), r.getFormat(), com.riseup.report.entity.enums.ReportPriority.HIGH);
                }
            }
        }
    }
}
