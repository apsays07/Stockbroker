package com.riseup.notification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "processed_events")
public class ProcessedEvent {

    @Id
    @Column(name = "event_id", length = 100)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt = Instant.now();

    public ProcessedEvent() {}

    public ProcessedEvent(String eventId, String eventType, Instant processedAt) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.processedAt = processedAt != null ? processedAt : Instant.now();
    }

    public static ProcessedEventBuilder builder() {
        return new ProcessedEventBuilder();
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public Instant getProcessedAt() { return processedAt; }
    public void setProcessedAt(Instant processedAt) { this.processedAt = processedAt; }

    public static class ProcessedEventBuilder {
        private String eventId;
        private String eventType;
        private Instant processedAt = Instant.now();

        ProcessedEventBuilder() {}

        public ProcessedEventBuilder eventId(String eventId) { this.eventId = eventId; return this; }
        public ProcessedEventBuilder eventType(String eventType) { this.eventType = eventType; return this; }
        public ProcessedEventBuilder processedAt(Instant processedAt) { this.processedAt = processedAt; return this; }

        public ProcessedEvent build() {
            return new ProcessedEvent(eventId, eventType, processedAt);
        }
    }
}
