package com.riseup.report.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "report_archive")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportArchive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", nullable = false, length = 100)
    private String reportId;

    @Column(name = "archive_tier", nullable = false, length = 30)
    @Builder.Default
    private String archiveTier = "GLACIER";

    @Column(name = "checksum_sha256", nullable = false, length = 128)
    private String checksumSha256;

    @Column(name = "archived_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant archivedAt = Instant.now();

    @Column(name = "requested_by", length = 100)
    private String requestedBy;

    @Column(name = "requested_at")
    private Instant requestedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "restoration_status", nullable = false, length = 30)
    @Builder.Default
    private String restorationStatus = "ARCHIVED";
}
