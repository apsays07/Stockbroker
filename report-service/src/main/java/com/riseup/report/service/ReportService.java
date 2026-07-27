package com.riseup.report.service;

import com.riseup.report.dto.ReportDownloadResponse;
import com.riseup.report.dto.ReportJobResponse;
import com.riseup.report.dto.ReportResponse;
import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportPriority;
import com.riseup.report.entity.enums.ReportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ReportService {

    ReportJobResponse submitReportJob(
            UUID userId,
            ReportType reportType,
            ReportFormat format,
            ReportPriority priority
    );

    ReportResponse getReportById(String reportId);

    ReportDownloadResponse generateDownloadLink(String reportId, String requestedBy, String clientIp, String userAgent);

    void cancelJob(String jobId, UUID userId);

    Page<ReportResponse> getReportHistoryForUser(UUID userId, Pageable pageable);

    void replayDeadLetterJob(String jobId);

    void restoreArchivedReport(String reportId, String requestedBy);
}
