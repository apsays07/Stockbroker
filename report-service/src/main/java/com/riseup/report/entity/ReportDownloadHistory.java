package com.riseup.report.entity;

import com.riseup.report.entity.enums.DownloadOutcome;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "report_download_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDownloadHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", nullable = false, length = 100)
    private String reportId;

    @Column(name = "downloaded_by", nullable = false, length = 100)
    private String downloadedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "download_outcome", nullable = false, length = 30)
    @Builder.Default
    private DownloadOutcome downloadOutcome = DownloadOutcome.SUCCESS;

    @Column(name = "failure_reason", length = 200)
    private String failureReason;

    @Column(name = "revocation_reason", length = 200)
    private String revocationReason;

    @Column(name = "client_ip", length = 50)
    private String clientIp;

    @Column(name = "user_agent", length = 300)
    private String userAgent;

    @Column(name = "downloaded_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant downloadedAt = Instant.now();
}
