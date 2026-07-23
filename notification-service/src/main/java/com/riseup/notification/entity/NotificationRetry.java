package com.riseup.notification.entity;

import com.riseup.notification.entity.enums.NotificationStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "notification_retry")
public class NotificationRetry extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_id", nullable = false)
    private Long notificationId;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "max_retries", nullable = false)
    private Integer maxRetries = 5;

    @Column(name = "next_retry_at", nullable = false)
    private Instant nextRetryAt;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationStatus status = NotificationStatus.RETRYING;

    public NotificationRetry() {}

    public NotificationRetry(Long id, Long notificationId, Integer retryCount, Integer maxRetries, Instant nextRetryAt, String lastError, NotificationStatus status) {
        this.id = id;
        this.notificationId = notificationId;
        this.retryCount = retryCount != null ? retryCount : 0;
        this.maxRetries = maxRetries != null ? maxRetries : 5;
        this.nextRetryAt = nextRetryAt;
        this.lastError = lastError;
        this.status = status != null ? status : NotificationStatus.RETRYING;
    }

    public static NotificationRetryBuilder builder() {
        return new NotificationRetryBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getNotificationId() { return notificationId; }
    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }
    public Integer getRetryCount() { return retryCount; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }
    public Integer getMaxRetries() { return maxRetries; }
    public void setMaxRetries(Integer maxRetries) { this.maxRetries = maxRetries; }
    public Instant getNextRetryAt() { return nextRetryAt; }
    public void setNextRetryAt(Instant nextRetryAt) { this.nextRetryAt = nextRetryAt; }
    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }
    public NotificationStatus getStatus() { return status; }
    public void setStatus(NotificationStatus status) { this.status = status; }

    public static class NotificationRetryBuilder {
        private Long id;
        private Long notificationId;
        private Integer retryCount = 0;
        private Integer maxRetries = 5;
        private Instant nextRetryAt;
        private String lastError;
        private NotificationStatus status = NotificationStatus.RETRYING;

        NotificationRetryBuilder() {}

        public NotificationRetryBuilder id(Long id) { this.id = id; return this; }
        public NotificationRetryBuilder notificationId(Long notificationId) { this.notificationId = notificationId; return this; }
        public NotificationRetryBuilder retryCount(Integer retryCount) { this.retryCount = retryCount; return this; }
        public NotificationRetryBuilder maxRetries(Integer maxRetries) { this.maxRetries = maxRetries; return this; }
        public NotificationRetryBuilder nextRetryAt(Instant nextRetryAt) { this.nextRetryAt = nextRetryAt; return this; }
        public NotificationRetryBuilder lastError(String lastError) { this.lastError = lastError; return this; }
        public NotificationRetryBuilder status(NotificationStatus status) { this.status = status; return this; }

        public NotificationRetry build() {
            return new NotificationRetry(id, notificationId, retryCount, maxRetries, nextRetryAt, lastError, status);
        }
    }
}
