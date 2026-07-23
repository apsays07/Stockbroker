package com.riseup.notification.entity;

import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationPriority;
import com.riseup.notification.entity.enums.NotificationStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "event_id", length = 100)
    private String eventId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationCategory category = NotificationCategory.GENERAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationPriority priority = NotificationPriority.NORMAL;

    @Column(nullable = false, length = 200)
    private String recipient;

    @Column(length = 300)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "notification_hash", nullable = false, length = 128)
    private String notificationHash;

    @Column(name = "notification_sequence", nullable = false)
    private Long notificationSequence = 1L;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationStatus status = NotificationStatus.CREATED;

    @Column(name = "read_status", nullable = false)
    private Boolean readStatus = false;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "max_retries", nullable = false)
    private Integer maxRetries = 5;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt = Instant.now();

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    public Notification() {}

    public Notification(Long id, String tenantId, String eventId, UUID userId, NotificationChannel channel,
                        NotificationCategory category, NotificationPriority priority, String recipient,
                        String subject, String content, String notificationHash, Long notificationSequence,
                        NotificationStatus status, Boolean readStatus, Instant readAt, Integer retryCount,
                        Integer maxRetries, Instant nextRetryAt, Instant expiresAt, Instant scheduledAt, Long version) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.eventId = eventId;
        this.userId = userId;
        this.channel = channel;
        this.category = category != null ? category : NotificationCategory.GENERAL;
        this.priority = priority != null ? priority : NotificationPriority.NORMAL;
        this.recipient = recipient;
        this.subject = subject;
        this.content = content;
        this.notificationHash = notificationHash;
        this.notificationSequence = notificationSequence != null ? notificationSequence : 1L;
        this.status = status != null ? status : NotificationStatus.CREATED;
        this.readStatus = readStatus != null ? readStatus : false;
        this.readAt = readAt;
        this.retryCount = retryCount != null ? retryCount : 0;
        this.maxRetries = maxRetries != null ? maxRetries : 5;
        this.nextRetryAt = nextRetryAt;
        this.expiresAt = expiresAt;
        this.scheduledAt = scheduledAt != null ? scheduledAt : Instant.now();
        this.version = version != null ? version : 0L;
    }

    public static NotificationBuilder builder() {
        return new NotificationBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel channel) { this.channel = channel; }
    public NotificationCategory getCategory() { return category; }
    public void setCategory(NotificationCategory category) { this.category = category; }
    public NotificationPriority getPriority() { return priority; }
    public void setPriority(NotificationPriority priority) { this.priority = priority; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getNotificationHash() { return notificationHash; }
    public void setNotificationHash(String notificationHash) { this.notificationHash = notificationHash; }
    public Long getNotificationSequence() { return notificationSequence; }
    public void setNotificationSequence(Long notificationSequence) { this.notificationSequence = notificationSequence; }
    public NotificationStatus getStatus() { return status; }
    public void setStatus(NotificationStatus status) { this.status = status; }
    public Boolean getReadStatus() { return readStatus; }
    public void setReadStatus(Boolean readStatus) { this.readStatus = readStatus; }
    public Instant getReadAt() { return readAt; }
    public void setReadAt(Instant readAt) { this.readAt = readAt; }
    public Integer getRetryCount() { return retryCount; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }
    public Integer getMaxRetries() { return maxRetries; }
    public void setMaxRetries(Integer maxRetries) { this.maxRetries = maxRetries; }
    public Instant getNextRetryAt() { return nextRetryAt; }
    public void setNextRetryAt(Instant nextRetryAt) { this.nextRetryAt = nextRetryAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public Instant getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(Instant scheduledAt) { this.scheduledAt = scheduledAt; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public static class NotificationBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String eventId;
        private UUID userId;
        private NotificationChannel channel;
        private NotificationCategory category = NotificationCategory.GENERAL;
        private NotificationPriority priority = NotificationPriority.NORMAL;
        private String recipient;
        private String subject;
        private String content;
        private String notificationHash;
        private Long notificationSequence = 1L;
        private NotificationStatus status = NotificationStatus.CREATED;
        private Boolean readStatus = false;
        private Instant readAt;
        private Integer retryCount = 0;
        private Integer maxRetries = 5;
        private Instant nextRetryAt;
        private Instant expiresAt;
        private Instant scheduledAt = Instant.now();
        private Long version = 0L;

        NotificationBuilder() {}

        public NotificationBuilder id(Long id) { this.id = id; return this; }
        public NotificationBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public NotificationBuilder eventId(String eventId) { this.eventId = eventId; return this; }
        public NotificationBuilder userId(UUID userId) { this.userId = userId; return this; }
        public NotificationBuilder channel(NotificationChannel channel) { this.channel = channel; return this; }
        public NotificationBuilder category(NotificationCategory category) { this.category = category; return this; }
        public NotificationBuilder priority(NotificationPriority priority) { this.priority = priority; return this; }
        public NotificationBuilder recipient(String recipient) { this.recipient = recipient; return this; }
        public NotificationBuilder subject(String subject) { this.subject = subject; return this; }
        public NotificationBuilder content(String content) { this.content = content; return this; }
        public NotificationBuilder notificationHash(String notificationHash) { this.notificationHash = notificationHash; return this; }
        public NotificationBuilder notificationSequence(Long notificationSequence) { this.notificationSequence = notificationSequence; return this; }
        public NotificationBuilder status(NotificationStatus status) { this.status = status; return this; }
        public NotificationBuilder readStatus(Boolean readStatus) { this.readStatus = readStatus; return this; }
        public NotificationBuilder readAt(Instant readAt) { this.readAt = readAt; return this; }
        public NotificationBuilder retryCount(Integer retryCount) { this.retryCount = retryCount; return this; }
        public NotificationBuilder maxRetries(Integer maxRetries) { this.maxRetries = maxRetries; return this; }
        public NotificationBuilder nextRetryAt(Instant nextRetryAt) { this.nextRetryAt = nextRetryAt; return this; }
        public NotificationBuilder expiresAt(Instant expiresAt) { this.expiresAt = expiresAt; return this; }
        public NotificationBuilder scheduledAt(Instant scheduledAt) { this.scheduledAt = scheduledAt; return this; }
        public NotificationBuilder version(Long version) { this.version = version; return this; }

        public Notification build() {
            return new Notification(id, tenantId, eventId, userId, channel, category, priority, recipient,
                    subject, content, notificationHash, notificationSequence, status, readStatus, readAt,
                    retryCount, maxRetries, nextRetryAt, expiresAt, scheduledAt, version);
        }
    }
}
