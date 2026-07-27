package com.riseup.report.service;

import com.riseup.report.audit.ReportAuditService;
import com.riseup.report.archive.ReportArchivalService;
import com.riseup.report.dto.ReportDownloadResponse;
import com.riseup.report.dto.ReportJobResponse;
import com.riseup.report.dto.ReportResponse;
import com.riseup.report.entity.Report;
import com.riseup.report.entity.ReportJob;
import com.riseup.report.entity.enums.DownloadOutcome;
import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.entity.enums.ReportPriority;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.exception.ReportNotFoundException;
import com.riseup.report.repository.ReportJobRepository;
import com.riseup.report.repository.ReportRepository;
import com.riseup.report.storage.StorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final ReportJobRepository reportJobRepository;
    private final ReportJobDispatcher jobDispatcher;
    private final StorageService storageService;
    private final ReportAuditService auditService;
    private final ReportArchivalService archivalService;

    @Value("${app.s3.presigned-url-ttl-seconds:900}")
    private long presignedUrlTtlSeconds;

    public ReportServiceImpl(
            ReportRepository reportRepository,
            ReportJobRepository reportJobRepository,
            ReportJobDispatcher jobDispatcher,
            StorageService storageService,
            ReportAuditService auditService,
            ReportArchivalService archivalService) {
        this.reportRepository = reportRepository;
        this.reportJobRepository = reportJobRepository;
        this.jobDispatcher = jobDispatcher;
        this.storageService = storageService;
        this.auditService = auditService;
        this.archivalService = archivalService;
    }

    @Override
    public ReportJobResponse submitReportJob(
            UUID userId, ReportType reportType, ReportFormat format, ReportPriority priority) {

        String jobId = "RPT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Instant snapshotTime = Instant.now();

        ReportJob job = ReportJob.builder()
                .id(jobId)
                .tenantId("riseup-enterprise")
                .userId(userId)
                .reportType(reportType)
                .format(format)
                .priority(priority)
                .status(ReportJobStatus.QUEUED)
                .snapshotTimestamp(snapshotTime)
                .retryCount(0)
                .maxRetries(5)
                .build();

        ReportJob saved = reportJobRepository.save(job);
        jobDispatcher.enqueue(saved);

        log.info("Report job submitted: id={}, reportType={}, userId={}", jobId, reportType, userId);
        return new ReportJobResponse(saved.getId(), saved.getReportType().name(), saved.getFormat().name(), saved.getStatus().name(), saved.getSnapshotTimestamp());
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResponse getReportById(String reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ReportNotFoundException("Report not found for id: " + reportId));
        return toResponse(report);
    }

    @Override
    public ReportDownloadResponse generateDownloadLink(String reportId, String requestedBy, String clientIp, String userAgent) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ReportNotFoundException("Report not found for id: " + reportId));

        if (report.getStatus() == ReportJobStatus.ARCHIVED) {
            auditService.recordDownloadAttempt(reportId, requestedBy, DownloadOutcome.FAILED, "Report archived in Glacier", clientIp, userAgent);
            throw new IllegalStateException("Report is archived in Glacier. Request restoration first via /api/v1/admin/reports/" + reportId + "/restore");
        }

        String downloadUrl = storageService.generatePresignedDownloadUrl(report.getStorageUri(), presignedUrlTtlSeconds);
        Instant expiresAt = Instant.now().plusSeconds(presignedUrlTtlSeconds);

        auditService.recordDownloadAttempt(reportId, requestedBy, DownloadOutcome.SUCCESS, null, clientIp, userAgent);
        log.info("Generated presigned download link for reportId={} requestedBy={}", reportId, requestedBy);

        return new ReportDownloadResponse(report.getId(), downloadUrl, expiresAt, report.getChecksumSha256());
    }

    @Override
    public void cancelJob(String jobId, UUID userId) {
        ReportJob job = reportJobRepository.findById(jobId)
                .orElseThrow(() -> new ReportNotFoundException("Report job not found for id: " + jobId));

        if (job.getStatus() == ReportJobStatus.COMPLETED || job.getStatus() == ReportJobStatus.FAILED) {
            throw new IllegalStateException("Cannot cancel job in terminal state: " + job.getStatus());
        }

        job.setStatus(ReportJobStatus.CANCELLED);
        reportJobRepository.save(job);
        log.info("Report job cancelled: id={}, userId={}", jobId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> getReportHistoryForUser(UUID userId, Pageable pageable) {
        return reportRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toResponse);
    }

    @Override
    public void replayDeadLetterJob(String jobId) {
        ReportJob job = reportJobRepository.findById(jobId)
                .orElseThrow(() -> new ReportNotFoundException("Report job not found for id: " + jobId));

        if (job.getStatus() != ReportJobStatus.DEAD_LETTER && job.getStatus() != ReportJobStatus.CORRUPTED) {
            throw new IllegalStateException("Only DEAD_LETTER or CORRUPTED jobs can be replayed. Current status: " + job.getStatus());
        }

        job.setStatus(ReportJobStatus.QUEUED);
        job.setRetryCount(0);
        ReportJob saved = reportJobRepository.save(job);
        jobDispatcher.enqueue(saved);
        log.info("Replayed report job id={}", jobId);
    }

    @Override
    public void restoreArchivedReport(String reportId, String requestedBy) {
        archivalService.requestRestoration(reportId, requestedBy);
    }

    private ReportResponse toResponse(Report r) {
        return new ReportResponse(
                r.getId(),
                r.getUserId(),
                r.getReportType().name(),
                r.getFormat().name(),
                r.getStorageUri(),
                r.getChecksumSha256(),
                r.getSizeBytes(),
                r.getTemplateVersion(),
                r.getStatus().name(),
                r.getSnapshotTimestamp(),
                r.getExpiresAt(),
                r.getCreatedAt()
        );
    }
}
