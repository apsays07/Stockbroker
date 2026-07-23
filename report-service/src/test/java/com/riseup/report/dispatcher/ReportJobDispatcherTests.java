package com.riseup.report.dispatcher;

import com.riseup.report.entity.ReportJob;
import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.entity.enums.ReportPriority;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.generator.ReportDataCollector;
import com.riseup.report.generator.ReportGenerator;
import com.riseup.report.repository.ReportJobRepository;
import com.riseup.report.repository.ReportRepository;
import com.riseup.report.service.ReportJobDispatcher;
import com.riseup.report.storage.StorageService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportJobDispatcherTests {

    @Mock private ReportJobRepository reportJobRepository;
    @Mock private ReportRepository reportRepository;
    @Mock private ReportDataCollector dataCollector;
    @Mock private StorageService storageService;
    @Mock private ReportGenerator mockGenerator;
    @Mock private MeterRegistry meterRegistry;
    @Mock private Counter mockCounter;
    @Mock private Timer mockTimer;

    private ReportJobDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        lenient().when(meterRegistry.counter(anyString())).thenReturn(mockCounter);
        lenient().when(meterRegistry.timer(anyString())).thenReturn(mockTimer);
        lenient().when(mockGenerator.getFormat()).thenReturn(ReportFormat.PDF);
        lenient().when(mockGenerator.generate(any(), any(), any(), any(), any())).thenReturn("MOCK PDF PAYLOAD".getBytes());
        lenient().when(storageService.uploadReport(any(), any(), any(), any(), any(), any())).thenReturn("s3://bucket/path.pdf");

        dispatcher = new ReportJobDispatcher(
                reportJobRepository,
                reportRepository,
                dataCollector,
                storageService,
                List.of(mockGenerator),
                meterRegistry
        );
        dispatcher.startWorkers();
    }

    @AfterEach
    void tearDown() {
        if (dispatcher != null) {
            dispatcher.shutdown();
        }
    }

    @Test
    void testProcessJobWithCasCheckSuccess() {
        ReportJob job = ReportJob.builder()
                .id("JOB-101")
                .tenantId("riseup-enterprise")
                .userId(UUID.randomUUID())
                .reportType(ReportType.TRADE_HISTORY)
                .format(ReportFormat.PDF)
                .priority(ReportPriority.HIGH)
                .status(ReportJobStatus.QUEUED)
                .snapshotTimestamp(Instant.now())
                .version(0L)
                .build();

        when(reportJobRepository.atomicStatusTransition("JOB-101", ReportJobStatus.QUEUED, ReportJobStatus.GENERATING, 0L))
                .thenReturn(1);

        dispatcher.processJobWithCasCheck(job);

        verify(reportRepository, times(1)).save(any());
    }

    @Test
    void testProcessJobWithCasCheckCancelledRaceCondition() {
        ReportJob job = ReportJob.builder()
                .id("JOB-102")
                .tenantId("riseup-enterprise")
                .userId(UUID.randomUUID())
                .reportType(ReportType.TRADE_HISTORY)
                .format(ReportFormat.PDF)
                .priority(ReportPriority.NORMAL)
                .status(ReportJobStatus.QUEUED)
                .snapshotTimestamp(Instant.now())
                .version(0L)
                .build();

        // 0 rows updated indicates job was cancelled concurrently
        when(reportJobRepository.atomicStatusTransition("JOB-102", ReportJobStatus.QUEUED, ReportJobStatus.GENERATING, 0L))
                .thenReturn(0);

        dispatcher.processJobWithCasCheck(job);

        // Should discard execution and not save to master reports table
        verify(reportRepository, never()).save(any());
    }
}
