package com.riseup.notification.entity;

import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "notification_delivery")
public class NotificationDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_id", nullable = false)
    private Long notificationId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationChannel channel;

    @Column(name = "provider_name", nullable = false, length = 100)
    private String providerName;

    @Column(name = "provider_message_id", length = 255)
    private String providerMessageId;

    @Column(name = "provider_status_code")
    private Integer providerStatusCode;

    @Column(name = "provider_response", columnDefinition = "TEXT")
    private String providerResponse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationStatus status;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "latency_ms", nullable = false)
    private Long latencyMs = 0L;

    @Column(name = "attempted_at", nullable = false)
    private Instant attemptedAt = Instant.now();

    public NotificationDelivery() {}

    public NotificationDelivery(Long id, Long notificationId, NotificationChannel channel, String providerName,
                                String providerMessageId, Integer providerStatusCode, String providerResponse,
                                NotificationStatus status, String errorMessage, Long latencyMs, Instant attemptedAt) {
        this.id = id;
        this.notificationId = notificationId;
        this.channel = channel;
        this.providerName = providerName;
        this.providerMessageId = providerMessageId;
        this.providerStatusCode = providerStatusCode;
        this.providerResponse = providerResponse;
        this.status = status;
        this.errorMessage = errorMessage;
        this.latencyMs = latencyMs != null ? latencyMs : 0L;
        this.attemptedAt = attemptedAt != null ? attemptedAt : Instant.now();
    }

    public static NotificationDeliveryBuilder builder() {
        return new NotificationDeliveryBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getNotificationId() { return notificationId; }
    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }
    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel channel) { this.channel = channel; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getProviderMessageId() { return providerMessageId; }
    public void setProviderMessageId(String providerMessageId) { this.providerMessageId = providerMessageId; }
    public Integer getProviderStatusCode() { return providerStatusCode; }
    public void setProviderStatusCode(Integer providerStatusCode) { this.providerStatusCode = providerStatusCode; }
    public String getProviderResponse() { return providerResponse; }
    public void setProviderResponse(String providerResponse) { this.providerResponse = providerResponse; }
    public NotificationStatus getStatus() { return status; }
    public void setStatus(NotificationStatus status) { this.status = status; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(Long latencyMs) { this.latencyMs = latencyMs; }
    public Instant getAttemptedAt() { return attemptedAt; }
    public void setAttemptedAt(Instant attemptedAt) { this.attemptedAt = attemptedAt; }

    public static class NotificationDeliveryBuilder {
        private Long id;
        private Long notificationId;
        private NotificationChannel channel;
        private String providerName;
        private String providerMessageId;
        private Integer providerStatusCode;
        private String providerResponse;
        private NotificationStatus status;
        private String errorMessage;
        private Long latencyMs = 0L;
        private Instant attemptedAt = Instant.now();

        NotificationDeliveryBuilder() {}

        public NotificationDeliveryBuilder id(Long id) { this.id = id; return this; }
        public NotificationDeliveryBuilder notificationId(Long notificationId) { this.notificationId = notificationId; return this; }
        public NotificationDeliveryBuilder channel(NotificationChannel channel) { this.channel = channel; return this; }
        public NotificationDeliveryBuilder providerName(String providerName) { this.providerName = providerName; return this; }
        public NotificationDeliveryBuilder providerMessageId(String providerMessageId) { this.providerMessageId = providerMessageId; return this; }
        public NotificationDeliveryBuilder providerStatusCode(Integer providerStatusCode) { this.providerStatusCode = providerStatusCode; return this; }
        public NotificationDeliveryBuilder providerResponse(String providerResponse) { this.providerResponse = providerResponse; return this; }
        public NotificationDeliveryBuilder status(NotificationStatus status) { this.status = status; return this; }
        public NotificationDeliveryBuilder errorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }
        public NotificationDeliveryBuilder latencyMs(Long latencyMs) { this.latencyMs = latencyMs; return this; }
        public NotificationDeliveryBuilder attemptedAt(Instant attemptedAt) { this.attemptedAt = attemptedAt; return this; }

        public NotificationDelivery build() {
            return new NotificationDelivery(id, notificationId, channel, providerName, providerMessageId,
                    providerStatusCode, providerResponse, status, errorMessage, latencyMs, attemptedAt);
        }
    }
}
