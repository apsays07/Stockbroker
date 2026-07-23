package com.riseup.report.scheduler;

import com.riseup.report.entity.ReportJob;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.repository.ReportJobRepository;
import com.riseup.report.service.ReportJobDispatcher;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
@Slf4j
public class ReportRetryScheduler {

    private final ReportJobRepository reportJobRepository;
    private final ReportJobDispatcher dispatcher;

    public ReportRetryScheduler(ReportJobRepository reportJobRepository, ReportJobDispatcher dispatcher) {
        this.reportJobRepository = reportJobRepository;
        this.dispatcher = dispatcher;
    }

    @Scheduled(fixedDelay = 30000)
    @SchedulerLock(name = "ReportRetryScheduler_processRetries", lockAtMostFor = "4m", lockAtLeastFor = "5s")
    @Transactional
    public void processRetries() {
        List<ReportJob> retries = reportJobRepository.findByStatusAndNextRetryAtLessThanEqual(ReportJobStatus.RETRYING, Instant.now());

        for (ReportJob job : retries) {
            job.setStatus(ReportJobStatus.QUEUED);
            reportJobRepository.save(job);
            dispatcher.enqueue(job);
            log.info("ReportRetryScheduler: re-queued retrying job id={}", job.getId());
        }
    }
}
