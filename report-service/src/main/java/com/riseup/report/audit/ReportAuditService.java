package com.riseup.report.audit;

import com.riseup.report.entity.ReportDownloadHistory;
import com.riseup.report.entity.enums.DownloadOutcome;
import com.riseup.report.repository.ReportDownloadHistoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
public class ReportAuditService {

    private final ReportDownloadHistoryRepository downloadHistoryRepository;

    public ReportAuditService(ReportDownloadHistoryRepository downloadHistoryRepository) {
        this.downloadHistoryRepository = downloadHistoryRepository;
    }

    @Transactional
    public void recordDownloadAttempt(
            String reportId,
            String downloadedBy,
            DownloadOutcome outcome,
            String failureReason,
            String clientIp,
            String userAgent) {

        ReportDownloadHistory history = ReportDownloadHistory.builder()
                .reportId(reportId)
                .downloadedBy(downloadedBy)
                .downloadOutcome(outcome)
                .failureReason(failureReason)
                .clientIp(clientIp)
                .userAgent(userAgent)
                .downloadedAt(Instant.now())
                .build();

        downloadHistoryRepository.save(history);
        log.info("Recorded download audit entry: reportId={}, outcome={}", reportId, outcome);
    }
}
