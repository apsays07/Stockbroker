package com.riseup.notification.entity;

import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreference extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationCategory category;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(name = "quiet_hours_start", length = 5)
    private String quietHoursStart;

    @Column(name = "quiet_hours_end", length = 5)
    private String quietHoursEnd;

    public NotificationPreference() {}

    public NotificationPreference(Long id, String tenantId, UUID userId, NotificationChannel channel,
                                  NotificationCategory category, Boolean enabled, String quietHoursStart, String quietHoursEnd) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.userId = userId;
        this.channel = channel;
        this.category = category;
        this.enabled = enabled != null ? enabled : true;
        this.quietHoursStart = quietHoursStart;
        this.quietHoursEnd = quietHoursEnd;
    }

    public static NotificationPreferenceBuilder builder() {
        return new NotificationPreferenceBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel channel) { this.channel = channel; }
    public NotificationCategory getCategory() { return category; }
    public void setCategory(NotificationCategory category) { this.category = category; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public String getQuietHoursStart() { return quietHoursStart; }
    public void setQuietHoursStart(String quietHoursStart) { this.quietHoursStart = quietHoursStart; }
    public String getQuietHoursEnd() { return quietHoursEnd; }
    public void setQuietHoursEnd(String quietHoursEnd) { this.quietHoursEnd = quietHoursEnd; }

    public static class NotificationPreferenceBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private UUID userId;
        private NotificationChannel channel;
        private NotificationCategory category;
        private Boolean enabled = true;
        private String quietHoursStart;
        private String quietHoursEnd;

        NotificationPreferenceBuilder() {}

        public NotificationPreferenceBuilder id(Long id) { this.id = id; return this; }
        public NotificationPreferenceBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public NotificationPreferenceBuilder userId(UUID userId) { this.userId = userId; return this; }
        public NotificationPreferenceBuilder channel(NotificationChannel channel) { this.channel = channel; return this; }
        public NotificationPreferenceBuilder category(NotificationCategory category) { this.category = category; return this; }
        public NotificationPreferenceBuilder enabled(Boolean enabled) { this.enabled = enabled; return this; }
        public NotificationPreferenceBuilder quietHoursStart(String quietHoursStart) { this.quietHoursStart = quietHoursStart; return this; }
        public NotificationPreferenceBuilder quietHoursEnd(String quietHoursEnd) { this.quietHoursEnd = quietHoursEnd; return this; }

        public NotificationPreference build() {
            return new NotificationPreference(id, tenantId, userId, channel, category, enabled, quietHoursStart, quietHoursEnd);
        }
    }
}
