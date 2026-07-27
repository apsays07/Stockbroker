package com.riseup.report.archive;

import com.riseup.report.entity.Report;
import com.riseup.report.entity.ReportArchive;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.repository.ReportArchiveRepository;
import com.riseup.report.repository.ReportRepository;
import com.riseup.report.storage.StorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
public class ReportArchivalService {

    private final ReportRepository reportRepository;
    private final ReportArchiveRepository archiveRepository;
    private final StorageService storageService;

    public ReportArchivalService(
            ReportRepository reportRepository,
            ReportArchiveRepository archiveRepository,
            StorageService storageService) {
        this.reportRepository = reportRepository;
        this.archiveRepository = archiveRepository;
        this.storageService = storageService;
    }

    @Transactional
    public void archiveReport(Report report) {
        log.info("ReportArchivalService: archiving report id={} to Glacier tier", report.getId());

        storageService.archiveToGlacier(report.getStorageUri());
        report.setStatus(ReportJobStatus.ARCHIVED);
        reportRepository.save(report);

        ReportArchive archive = ReportArchive.builder()
                .reportId(report.getId())
                .archiveTier("GLACIER")
                .checksumSha256(report.getChecksumSha256())
                .archivedAt(Instant.now())
                .restorationStatus("ARCHIVED")
                .build();

        archiveRepository.save(archive);
    }

    @Transactional
    public void requestRestoration(String reportId, String requestedBy) {
        ReportArchive archive = archiveRepository.findByReportId(reportId)
                .orElseGet(() -> ReportArchive.builder()
                        .reportId(reportId)
                        .archiveTier("GLACIER")
                        .checksumSha256("SHA256-RESTORE")
                        .build());

        archive.setRequestedBy(requestedBy);
        archive.setRequestedAt(Instant.now());
        archive.setRestorationStatus("RESTORING");
        archiveRepository.save(archive);

        log.info("ReportArchivalService: initiated Glacier restoration for report id={} by {}", reportId, requestedBy);
    }
}
