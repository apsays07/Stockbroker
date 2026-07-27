package com.riseup.notification.dto;

import java.time.Instant;
import java.util.UUID;

public class NotificationDTO {
    private Long id;
    private String tenantId;
    private String eventId;
    private UUID userId;
    private String channel;
    private String category;
    private String priority;
    private String recipient;
    private String subject;
    private String content;
    private Long notificationSequence;
    private String status;
    private Boolean readStatus;
    private Instant readAt;
    private Instant createdAt;

    public NotificationDTO() {}

    public NotificationDTO(Long id, String tenantId, String eventId, UUID userId, String channel, String category,
                           String priority, String recipient, String subject, String content, Long notificationSequence,
                           String status, Boolean readStatus, Instant readAt, Instant createdAt) {
        this.id = id;
        this.tenantId = tenantId;
        this.eventId = eventId;
        this.userId = userId;
        this.channel = channel;
        this.category = category;
        this.priority = priority;
        this.recipient = recipient;
        this.subject = subject;
        this.content = content;
        this.notificationSequence = notificationSequence;
        this.status = status;
        this.readStatus = readStatus;
        this.readAt = readAt;
        this.createdAt = createdAt;
    }

    public static NotificationDTOBuilder builder() {
        return new NotificationDTOBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Long getNotificationSequence() { return notificationSequence; }
    public void setNotificationSequence(Long notificationSequence) { this.notificationSequence = notificationSequence; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getReadStatus() { return readStatus; }
    public void setReadStatus(Boolean readStatus) { this.readStatus = readStatus; }
    public Instant getReadAt() { return readAt; }
    public void setReadAt(Instant readAt) { this.readAt = readAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static class NotificationDTOBuilder {
        private Long id;
        private String tenantId;
        private String eventId;
        private UUID userId;
        private String channel;
        private String category;
        private String priority;
        private String recipient;
        private String subject;
        private String content;
        private Long notificationSequence;
        private String status;
        private Boolean readStatus;
        private Instant readAt;
        private Instant createdAt;

        NotificationDTOBuilder() {}

        public NotificationDTOBuilder id(Long id) { this.id = id; return this; }
        public NotificationDTOBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public NotificationDTOBuilder eventId(String eventId) { this.eventId = eventId; return this; }
        public NotificationDTOBuilder userId(UUID userId) { this.userId = userId; return this; }
        public NotificationDTOBuilder channel(String channel) { this.channel = channel; return this; }
        public NotificationDTOBuilder category(String category) { this.category = category; return this; }
        public NotificationDTOBuilder priority(String priority) { this.priority = priority; return this; }
        public NotificationDTOBuilder recipient(String recipient) { this.recipient = recipient; return this; }
        public NotificationDTOBuilder subject(String subject) { this.subject = subject; return this; }
        public NotificationDTOBuilder content(String content) { this.content = content; return this; }
        public NotificationDTOBuilder notificationSequence(Long notificationSequence) { this.notificationSequence = notificationSequence; return this; }
        public NotificationDTOBuilder status(String status) { this.status = status; return this; }
        public NotificationDTOBuilder readStatus(Boolean readStatus) { this.readStatus = readStatus; return this; }
        public NotificationDTOBuilder readAt(Instant readAt) { this.readAt = readAt; return this; }
        public NotificationDTOBuilder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }

        public NotificationDTO build() {
            return new NotificationDTO(id, tenantId, eventId, userId, channel, category, priority, recipient,
                    subject, content, notificationSequence, status, readStatus, readAt, createdAt);
        }
    }
}
