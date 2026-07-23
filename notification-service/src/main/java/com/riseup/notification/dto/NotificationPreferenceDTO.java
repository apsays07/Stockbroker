package com.riseup.notification.dto;

import java.util.UUID;

public class NotificationPreferenceDTO {
    private Long id;
    private UUID userId;
    private String channel;
    private String category;
    private Boolean enabled;
    private String quietHoursStart;
    private String quietHoursEnd;

    public NotificationPreferenceDTO() {}

    public NotificationPreferenceDTO(Long id, UUID userId, String channel, String category, Boolean enabled,
                                   String quietHoursStart, String quietHoursEnd) {
        this.id = id;
        this.userId = userId;
        this.channel = channel;
        this.category = category;
        this.enabled = enabled;
        this.quietHoursStart = quietHoursStart;
        this.quietHoursEnd = quietHoursEnd;
    }

    public static NotificationPreferenceDTOBuilder builder() {
        return new NotificationPreferenceDTOBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public String getQuietHoursStart() { return quietHoursStart; }
    public void setQuietHoursStart(String quietHoursStart) { this.quietHoursStart = quietHoursStart; }
    public String getQuietHoursEnd() { return quietHoursEnd; }
    public void setQuietHoursEnd(String quietHoursEnd) { this.quietHoursEnd = quietHoursEnd; }

    public static class NotificationPreferenceDTOBuilder {
        private Long id;
        private UUID userId;
        private String channel;
        private String category;
        private Boolean enabled;
        private String quietHoursStart;
        private String quietHoursEnd;

        NotificationPreferenceDTOBuilder() {}

        public NotificationPreferenceDTOBuilder id(Long id) { this.id = id; return this; }
        public NotificationPreferenceDTOBuilder userId(UUID userId) { this.userId = userId; return this; }
        public NotificationPreferenceDTOBuilder channel(String channel) { this.channel = channel; return this; }
        public NotificationPreferenceDTOBuilder category(String category) { this.category = category; return this; }
        public NotificationPreferenceDTOBuilder enabled(Boolean enabled) { this.enabled = enabled; return this; }
        public NotificationPreferenceDTOBuilder quietHoursStart(String quietHoursStart) { this.quietHoursStart = quietHoursStart; return this; }
        public NotificationPreferenceDTOBuilder quietHoursEnd(String quietHoursEnd) { this.quietHoursEnd = quietHoursEnd; return this; }

        public NotificationPreferenceDTO build() {
            return new NotificationPreferenceDTO(id, userId, channel, category, enabled, quietHoursStart, quietHoursEnd);
        }
    }
}
