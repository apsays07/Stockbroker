package com.riseup.report.entity;

import com.riseup.report.entity.enums.TemplateStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "report_templates", uniqueConstraints = {
        @UniqueConstraint(name = "uk_template_key_version_locale", columnNames = {"tenant_id", "template_key", "version", "locale"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportTemplate extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    @Builder.Default
    private String tenantId = "riseup-enterprise";

    @Column(name = "template_key", nullable = false, length = 100)
    private String templateKey;

    @Column(name = "version", nullable = false)
    @Builder.Default
    private int version = 1;

    @Column(name = "locale", nullable = false, length = 10)
    @Builder.Default
    private String locale = "en_US";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private TemplateStatus status = TemplateStatus.PUBLISHED;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "header_logo_uri", length = 500)
    private String headerLogoUri;

    @Column(name = "watermark_text", length = 200)
    @Builder.Default
    private String watermarkText = "RISEUP CONFIDENTIAL";

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
