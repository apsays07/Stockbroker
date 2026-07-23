package com.riseup.notification.entity;

import com.riseup.notification.entity.enums.OutboxStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    @Column(length = 100)
    private String id;

    @Column(name = "aggregate_type", nullable = false, length = 100)
    private String aggregateType;

    @Column(name = "aggregate_id", nullable = false, length = 100)
    private String aggregateId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OutboxStatus status = OutboxStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "published_at")
    private Instant publishedAt;

    public OutboxEvent() {}

    public OutboxEvent(String id, String aggregateType, String aggregateId, String eventType, String payload,
                       OutboxStatus status, Instant createdAt, Instant publishedAt) {
        this.id = id;
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;
        this.status = status != null ? status : OutboxStatus.PENDING;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.publishedAt = publishedAt;
    }

    public static OutboxEventBuilder builder() {
        return new OutboxEventBuilder();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAggregateType() { return aggregateType; }
    public void setAggregateType(String aggregateType) { this.aggregateType = aggregateType; }
    public String getAggregateId() { return aggregateId; }
    public void setAggregateId(String aggregateId) { this.aggregateId = aggregateId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }
    public OutboxStatus getStatus() { return status; }
    public void setStatus(OutboxStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }

    public static class OutboxEventBuilder {
        private String id;
        private String aggregateType;
        private String aggregateId;
        private String eventType;
        private String payload;
        private OutboxStatus status = OutboxStatus.PENDING;
        private Instant createdAt = Instant.now();
        private Instant publishedAt;

        OutboxEventBuilder() {}

        public OutboxEventBuilder id(String id) { this.id = id; return this; }
        public OutboxEventBuilder aggregateType(String aggregateType) { this.aggregateType = aggregateType; return this; }
        public OutboxEventBuilder aggregateId(String aggregateId) { this.aggregateId = aggregateId; return this; }
        public OutboxEventBuilder eventType(String eventType) { this.eventType = eventType; return this; }
        public OutboxEventBuilder payload(String payload) { this.payload = payload; return this; }
        public OutboxEventBuilder status(OutboxStatus status) { this.status = status; return this; }
        public OutboxEventBuilder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public OutboxEventBuilder publishedAt(Instant publishedAt) { this.publishedAt = publishedAt; return this; }

        public OutboxEvent build() {
            return new OutboxEvent(id, aggregateType, aggregateId, eventType, payload, status, createdAt, publishedAt);
        }
    }
}
