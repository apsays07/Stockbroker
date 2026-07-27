package com.riseup.report.entity;

import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.entity.enums.ReportType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report extends BaseEntity {

    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    @Builder.Default
    private String tenantId = "riseup-enterprise";

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false, length = 50)
    private ReportType reportType;

    @Enumerated(EnumType.STRING)
    @Column(name = "format", nullable = false, length = 20)
    private ReportFormat format;

    @Column(name = "storage_uri", nullable = false, length = 500)
    private String storageUri;

    @Column(name = "checksum_sha256", nullable = false, length = 128)
    private String checksumSha256;

    @Column(name = "size_bytes", nullable = false)
    @Builder.Default
    private Long sizeBytes = 0L;

    @Column(name = "template_version", nullable = false)
    @Builder.Default
    private int templateVersion = 1;

    @Column(name = "generator_version", nullable = false, length = 20)
    @Builder.Default
    private String generatorVersion = "1.0";

    @Column(name = "schema_version", nullable = false, length = 20)
    @Builder.Default
    private String schemaVersion = "1.0";

    @Column(name = "generation_duration_ms", nullable = false)
    @Builder.Default
    private Long generationDurationMs = 0L;

    @Column(name = "snapshot_timestamp", nullable = false)
    @Builder.Default
    private Instant snapshotTimestamp = Instant.now();

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private ReportJobStatus status = ReportJobStatus.COMPLETED;
}
