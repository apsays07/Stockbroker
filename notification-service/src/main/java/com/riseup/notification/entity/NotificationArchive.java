package com.riseup.notification.entity;

import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_archive")
public class NotificationArchive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_id", nullable = false)
    private Long notificationId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationCategory category = NotificationCategory.GENERAL;

    @Column(length = 300)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "archived_at", nullable = false)
    private Instant archivedAt = Instant.now();

    @Column(name = "checksum_sha256", nullable = false, length = 64)
    private String checksumSha256;

    public NotificationArchive() {}

    public NotificationArchive(Long id, Long notificationId, UUID userId, NotificationChannel channel,
                              NotificationCategory category, String subject, String content, Instant archivedAt, String checksumSha256) {
        this.id = id;
        this.notificationId = notificationId;
        this.userId = userId;
        this.channel = channel;
        this.category = category != null ? category : NotificationCategory.GENERAL;
        this.subject = subject;
        this.content = content;
        this.archivedAt = archivedAt != null ? archivedAt : Instant.now();
        this.checksumSha256 = checksumSha256;
    }

    public static NotificationArchiveBuilder builder() {
        return new NotificationArchiveBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getNotificationId() { return notificationId; }
    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel channel) { this.channel = channel; }
    public NotificationCategory getCategory() { return category; }
    public void setCategory(NotificationCategory category) { this.category = category; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Instant getArchivedAt() { return archivedAt; }
    public void setArchivedAt(Instant archivedAt) { this.archivedAt = archivedAt; }
    public String getChecksumSha256() { return checksumSha256; }
    public void setChecksumSha256(String checksumSha256) { this.checksumSha256 = checksumSha256; }

    public static class NotificationArchiveBuilder {
        private Long id;
        private Long notificationId;
        private UUID userId;
        private NotificationChannel channel;
        private NotificationCategory category = NotificationCategory.GENERAL;
        private String subject;
        private String content;
        private Instant archivedAt = Instant.now();
        private String checksumSha256;

        NotificationArchiveBuilder() {}

        public NotificationArchiveBuilder id(Long id) { this.id = id; return this; }
        public NotificationArchiveBuilder notificationId(Long notificationId) { this.notificationId = notificationId; return this; }
        public NotificationArchiveBuilder userId(UUID userId) { this.userId = userId; return this; }
        public NotificationArchiveBuilder channel(NotificationChannel channel) { this.channel = channel; return this; }
        public NotificationArchiveBuilder category(NotificationCategory category) { this.category = category; return this; }
        public NotificationArchiveBuilder subject(String subject) { this.subject = subject; return this; }
        public NotificationArchiveBuilder content(String content) { this.content = content; return this; }
        public NotificationArchiveBuilder archivedAt(Instant archivedAt) { this.archivedAt = archivedAt; return this; }
        public NotificationArchiveBuilder checksumSha256(String checksumSha256) { this.checksumSha256 = checksumSha256; return this; }

        public NotificationArchive build() {
            return new NotificationArchive(id, notificationId, userId, channel, category, subject, content, archivedAt, checksumSha256);
        }
    }
}
