package com.riseup.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public class NotificationRequest {

    @NotNull
    private UUID userId;

    private String recipient;

    @NotBlank
    private String channel;

    private String category;
    private String priority;
    private String templateKey;
    private Map<String, Object> variables;

    public NotificationRequest() {}

    public NotificationRequest(UUID userId, String recipient, String channel, String category, String priority,
                               String templateKey, Map<String, Object> variables) {
        this.userId = userId;
        this.recipient = recipient;
        this.channel = channel;
        this.category = category;
        this.priority = priority;
        this.templateKey = templateKey;
        this.variables = variables;
    }

    public static NotificationRequestBuilder builder() {
        return new NotificationRequestBuilder();
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getTemplateKey() { return templateKey; }
    public void setTemplateKey(String templateKey) { this.templateKey = templateKey; }
    public Map<String, Object> getVariables() { return variables; }
    public void setVariables(Map<String, Object> variables) { this.variables = variables; }

    public static class NotificationRequestBuilder {
        private UUID userId;
        private String recipient;
        private String channel;
        private String category;
        private String priority;
        private String templateKey;
        private Map<String, Object> variables;

        NotificationRequestBuilder() {}

        public NotificationRequestBuilder userId(UUID userId) { this.userId = userId; return this; }
        public NotificationRequestBuilder recipient(String recipient) { this.recipient = recipient; return this; }
        public NotificationRequestBuilder channel(String channel) { this.channel = channel; return this; }
        public NotificationRequestBuilder category(String category) { this.category = category; return this; }
        public NotificationRequestBuilder priority(String priority) { this.priority = priority; return this; }
        public NotificationRequestBuilder templateKey(String templateKey) { this.templateKey = templateKey; return this; }
        public NotificationRequestBuilder variables(Map<String, Object> variables) { this.variables = variables; return this; }

        public NotificationRequest build() {
            return new NotificationRequest(userId, recipient, channel, category, priority, templateKey, variables);
        }
    }
}
