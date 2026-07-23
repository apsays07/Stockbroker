package com.riseup.report.service;

import com.riseup.report.archive.ReportArchivalService;
import com.riseup.report.audit.ReportAuditService;
import com.riseup.report.dto.ReportDownloadResponse;
import com.riseup.report.dto.ReportJobResponse;
import com.riseup.report.entity.Report;
import com.riseup.report.entity.ReportJob;
import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.entity.enums.ReportPriority;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.repository.ReportJobRepository;
import com.riseup.report.repository.ReportRepository;
import com.riseup.report.storage.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTests {

    @Mock private ReportRepository reportRepository;
    @Mock private ReportJobRepository reportJobRepository;
    @Mock private ReportJobDispatcher jobDispatcher;
    @Mock private StorageService storageService;
    @Mock private ReportAuditService auditService;
    @Mock private ReportArchivalService archivalService;

    private ReportServiceImpl reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportServiceImpl(
                reportRepository,
                reportJobRepository,
                jobDispatcher,
                storageService,
                auditService,
                archivalService
        );
    }

    @Test
    void testSubmitReportJobSuccess() {
        UUID userId = UUID.randomUUID();
        when(reportJobRepository.save(any(ReportJob.class))).thenAnswer(i -> i.getArgument(0));

        ReportJobResponse response = reportService.submitReportJob(userId, ReportType.PORTFOLIO_SUMMARY, ReportFormat.PDF, ReportPriority.HIGH);

        assertNotNull(response);
        assertNotNull(response.getJobId());
        assertEquals("PORTFOLIO_SUMMARY", response.getReportType());
        assertEquals("PDF", response.getFormat());
        assertEquals("QUEUED", response.getStatus());

        verify(jobDispatcher, times(1)).enqueue(any(ReportJob.class));
    }

    @Test
    void testGenerateDownloadLinkSuccess() {
        String reportId = "RPT-123456";
        Report report = Report.builder()
                .id(reportId)
                .userId(UUID.randomUUID())
                .reportType(ReportType.TRADE_HISTORY)
                .format(ReportFormat.PDF)
                .storageUri("s3://bucket/rpt-123456.pdf")
                .checksumSha256("SHA256HASH")
                .status(ReportJobStatus.COMPLETED)
                .build();

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));
        when(storageService.generatePresignedDownloadUrl(anyString(), anyLong()))
                .thenReturn("https://s3.amazonaws.com/bucket/rpt-123456.pdf?token=abc");

        ReportDownloadResponse download = reportService.generateDownloadLink(reportId, "user1", "127.0.0.1", "JUnit");

        assertNotNull(download);
        assertEquals(reportId, download.getReportId());
        assertTrue(download.getDownloadUrl().contains("https://s3.amazonaws.com/"));
        assertEquals("SHA256HASH", download.getChecksumSha256());
    }
}
