package com.riseup.report.service;

import com.riseup.report.entity.Report;
import com.riseup.report.entity.ReportJob;
import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.entity.enums.ReportPriority;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.generator.ReportDataCollector;
import com.riseup.report.generator.ReportGenerator;
import com.riseup.report.repository.ReportJobRepository;
import com.riseup.report.repository.ReportRepository;
import com.riseup.report.storage.StorageService;
import com.riseup.report.util.ChecksumCalculator;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ReportJobDispatcher {

    private final ReportJobRepository reportJobRepository;
    private final ReportRepository reportRepository;
    private final ReportDataCollector dataCollector;
    private final StorageService storageService;
    private final Map<String, ReportGenerator> generatorsMap;

    private final PriorityBlockingQueue<ReportJob> priorityQueue = new PriorityBlockingQueue<>(
            100, (j1, j2) -> {
        int p1 = getPriorityWeight(j1.getPriority());
        int p2 = getPriorityWeight(j2.getPriority());
        if (p1 != p2) return Integer.compare(p2, p1);
        return j1.getSnapshotTimestamp().compareTo(j2.getSnapshotTimestamp());
    });

    private ExecutorService workerThreadPool;

    @Value("${app.workers.high-priority-threads:8}")
    private int highPriorityThreads;

    @Value("${app.workers.normal-priority-threads:4}")
    private int normalPriorityThreads;

    @Value("${app.workers.low-priority-threads:2}")
    private int lowPriorityThreads;

    private final Counter generatedCounter;
    private final Counter failedCounter;
    private final Counter retryCounter;
    private final Timer generationTimer;
    private final Timer uploadTimer;

    public ReportJobDispatcher(
            ReportJobRepository reportJobRepository,
            ReportRepository reportRepository,
            ReportDataCollector dataCollector,
            StorageService storageService,
            List<ReportGenerator> generators,
            MeterRegistry meterRegistry) {
        this.reportJobRepository = reportJobRepository;
        this.reportRepository = reportRepository;
        this.dataCollector = dataCollector;
        this.storageService = storageService;
        this.generatorsMap = generators.stream()
                .collect(Collectors.toMap(g -> g.getFormat().name(), Function.identity()));

        this.generatedCounter = meterRegistry.counter("report_generated_total");
        this.failedCounter = meterRegistry.counter("report_failed_total");
        this.retryCounter = meterRegistry.counter("report_retry_total");
        this.generationTimer = meterRegistry.timer("report_generation_duration_seconds");
        this.uploadTimer = meterRegistry.timer("report_upload_duration_seconds");
    }

    @PostConstruct
    public void startWorkers() {
        if (highPriorityThreads <= 0) highPriorityThreads = 8;
        if (normalPriorityThreads <= 0) normalPriorityThreads = 4;
        if (lowPriorityThreads <= 0) lowPriorityThreads = 2;

        int totalWorkers = highPriorityThreads + normalPriorityThreads + lowPriorityThreads;
        log.info("Starting ReportJobDispatcher with {} worker threads", totalWorkers);
        workerThreadPool = Executors.newFixedThreadPool(totalWorkers);

        for (int i = 0; i < totalWorkers; i++) {
            workerThreadPool.submit(this::processQueueLoop);
        }
    }

    @PreDestroy
    public void shutdown() {
        log.info("Shutting down ReportJobDispatcher worker pool...");
        if (workerThreadPool != null) {
            workerThreadPool.shutdown();
            try {
                if (!workerThreadPool.awaitTermination(5, TimeUnit.SECONDS)) {
                    workerThreadPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                workerThreadPool.shutdownNow();
            }
        }
    }

    public void enqueue(ReportJob job) {
        priorityQueue.offer(job);
        log.debug("Enqueued report job id={}, priority={}", job.getId(), job.getPriority());
    }

    private void processQueueLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                ReportJob job = priorityQueue.poll(1, TimeUnit.SECONDS);
                if (job != null) {
                    processJobWithCasCheck(job);
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ex) {
                log.error("Unexpected error in report worker thread", ex);
            }
        }
    }

    @Transactional
    public void processJobWithCasCheck(ReportJob job) {
        // Atomic CAS check to resolve cancellation race condition
        int updatedRows = reportJobRepository.atomicStatusTransition(
                job.getId(), ReportJobStatus.QUEUED, ReportJobStatus.GENERATING, job.getVersion()
        );

        if (updatedRows == 0) {
            log.info("Report job id={} was cancelled or state changed concurrently. Discarding worker execution.", job.getId());
            return;
        }

        long startGen = System.currentTimeMillis();
        try {
            ReportGenerator generator = generatorsMap.get(job.getFormat().name());
            if (generator == null) {
                throw new IllegalStateException("No generator registered for format: " + job.getFormat());
            }

            var dataset = dataCollector.collectDataset(job.getReportType(), job.getUserId(), job.getSnapshotTimestamp());
            byte[] filePayload = generator.generate(job.getReportType(), job.getUserId(), job.getSnapshotTimestamp(), dataset, "RISEUP CONFIDENTIAL");
            long genDurationMs = System.currentTimeMillis() - startGen;

            // Storage Upload
            long startUpload = System.currentTimeMillis();

            int updatedCasUpload = reportJobRepository.atomicStatusTransition(
                    job.getId(), ReportJobStatus.GENERATING, ReportJobStatus.UPLOADING, job.getVersion() + 1
            );

            String checksum = ChecksumCalculator.calculateSha256(filePayload);
            String storageUri = storageService.uploadReport(
                    job.getTenantId(), job.getUserId(), job.getReportType().name(), job.getId(), job.getFormat().name().toLowerCase(), filePayload
            );

            // Persist Master Report Record
            Report report = Report.builder()
                    .id(job.getId())
                    .tenantId(job.getTenantId())
                    .userId(job.getUserId())
                    .reportType(job.getReportType())
                    .format(job.getFormat())
                    .storageUri(storageUri)
                    .checksumSha256(checksum)
                    .sizeBytes((long) filePayload.length)
                    .templateVersion(1)
                    .generatorVersion("1.0")
                    .schemaVersion("1.0")
                    .generationDurationMs(genDurationMs)
                    .snapshotTimestamp(job.getSnapshotTimestamp())
                    .expiresAt(Instant.now().plusSeconds(86400 * 30)) // Default 30 day TTL
                    .status(ReportJobStatus.COMPLETED)
                    .build();

            reportRepository.save(report);

            job.setStatus(ReportJobStatus.COMPLETED);
            reportJobRepository.save(job);

            generatedCounter.increment();
            log.info("Report generated and stored successfully: id={}, size={} bytes", job.getId(), filePayload.length);
        } catch (Exception ex) {
            log.error("Report generation failed for job id={}: {}", job.getId(), ex.getMessage(), ex);
            handleFailure(job, ex.getMessage());
        }
    }

    private void handleFailure(ReportJob job, String errorMessage) {
        if (job.getRetryCount() < job.getMaxRetries()) {
            job.setRetryCount(job.getRetryCount() + 1);
            long delaySec = (long) (30 * Math.pow(2, job.getRetryCount() - 1));
            job.setNextRetryAt(Instant.now().plusSeconds(delaySec));
            job.setStatus(ReportJobStatus.RETRYING);
            job.setErrorMessage(errorMessage);
            reportJobRepository.save(job);
            retryCounter.increment();
            log.warn("Report job queued for retry (attempt {}/{}): id={}", job.getRetryCount(), job.getMaxRetries(), job.getId());
        } else {
            job.setStatus(ReportJobStatus.DEAD_LETTER);
            job.setErrorMessage(errorMessage);
            reportJobRepository.save(job);
            failedCounter.increment();
            log.error("Report job exceeded max retries. Moved to DEAD_LETTER: id={}", job.getId());
        }
    }

    private int getPriorityWeight(ReportPriority priority) {
        if (priority == ReportPriority.HIGH) return 3;
        if (priority == ReportPriority.NORMAL) return 2;
        return 1;
    }
}
