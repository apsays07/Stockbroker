package com.riseup.notification.entity;

import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.TemplateStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "notification_templates")
public class NotificationTemplate extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "template_key", nullable = false, length = 100)
    private String templateKey;

    @Column(nullable = false)
    private Integer version = 1;

    @Column(name = "subject_format", length = 300)
    private String subjectFormat;

    @Column(name = "body_content", nullable = false, columnDefinition = "TEXT")
    private String bodyContent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationChannel channel;

    @Column(nullable = false, length = 10)
    private String locale = "en_US";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TemplateStatus status = TemplateStatus.PUBLISHED;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public NotificationTemplate() {}

    public NotificationTemplate(Long id, String tenantId, String templateKey, Integer version, String subjectFormat,
                                String bodyContent, NotificationChannel channel, String locale, TemplateStatus status, Boolean isActive) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.templateKey = templateKey;
        this.version = version != null ? version : 1;
        this.subjectFormat = subjectFormat;
        this.bodyContent = bodyContent;
        this.channel = channel;
        this.locale = locale != null ? locale : "en_US";
        this.status = status != null ? status : TemplateStatus.PUBLISHED;
        this.isActive = isActive != null ? isActive : true;
    }

    public static NotificationTemplateBuilder builder() {
        return new NotificationTemplateBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getTemplateKey() { return templateKey; }
    public void setTemplateKey(String templateKey) { this.templateKey = templateKey; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getSubjectFormat() { return subjectFormat; }
    public void setSubjectFormat(String subjectFormat) { this.subjectFormat = subjectFormat; }
    public String getBodyContent() { return bodyContent; }
    public void setBodyContent(String bodyContent) { this.bodyContent = bodyContent; }
    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel channel) { this.channel = channel; }
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
    public TemplateStatus getStatus() { return status; }
    public void setStatus(TemplateStatus status) { this.status = status; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public static class NotificationTemplateBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String templateKey;
        private Integer version = 1;
        private String subjectFormat;
        private String bodyContent;
        private NotificationChannel channel;
        private String locale = "en_US";
        private TemplateStatus status = TemplateStatus.PUBLISHED;
        private Boolean isActive = true;

        NotificationTemplateBuilder() {}

        public NotificationTemplateBuilder id(Long id) { this.id = id; return this; }
        public NotificationTemplateBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public NotificationTemplateBuilder templateKey(String templateKey) { this.templateKey = templateKey; return this; }
        public NotificationTemplateBuilder version(Integer version) { this.version = version; return this; }
        public NotificationTemplateBuilder subjectFormat(String subjectFormat) { this.subjectFormat = subjectFormat; return this; }
        public NotificationTemplateBuilder bodyContent(String bodyContent) { this.bodyContent = bodyContent; return this; }
        public NotificationTemplateBuilder channel(NotificationChannel channel) { this.channel = channel; return this; }
        public NotificationTemplateBuilder locale(String locale) { this.locale = locale; return this; }
        public NotificationTemplateBuilder status(TemplateStatus status) { this.status = status; return this; }
        public NotificationTemplateBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }

        public NotificationTemplate build() {
            return new NotificationTemplate(id, tenantId, templateKey, version, subjectFormat, bodyContent, channel, locale, status, isActive);
        }
    }
}
