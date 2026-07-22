# Apache Kafka Event Streaming & Event-Driven Architecture Guide

This guide details the Apache Kafka integration and event-driven architecture implemented inside the RiseUp Enterprise Stock Brokerage Platform.

---

## 1. Architectural Overview

Decoupled asynchronous event processing decouples core transactions from side effects like email dispatch, auditing, statistics calculation, and cache invalidation.

```mermaid
graph TD
    Client[REST Client / Browser]
    Service[Auth/Order/Wallet Service]
    DB[(PostgreSQL)]
    KafkaBus[Apache Kafka Broker]
    NotificationConsumer[Notification Consumer]
    AuditConsumer[Audit Consumer]
    AnalyticsConsumer[Analytics Consumer]
    CacheConsumer[Cache Consumer]
    RedisCache[(Redis Cache)]

    Client -->|HTTP Requests| Service
    Service -->|Write DB| DB
    Service -.->|Async Publish Event| KafkaBus
    
    KafkaBus -->|Consume notification-events| NotificationConsumer
    KafkaBus -->|Consume audit-events| AuditConsumer
    KafkaBus -->|Consume order/wallet/user events| AnalyticsConsumer
    KafkaBus -->|Consume portfolio/watchlist events| CacheConsumer

    NotificationConsumer -->|Send Email/SMS| Notifications[SMTP / Twilio]
    AuditConsumer -->|Asynchronous Logs| DB
    CacheConsumer -->|Evict Region| RedisCache
```

---

## 2. Topic Layout & Partition Mappings

To enable predictable message ordering and concurrent processing, topics are partitioned using specific resource keys.

| Topic Name | Partitions | Retention Period | Partitioning Key |
| :--- | :---: | :---: | :--- |
| `user-events` | 3 | 7 Days | `userId` |
| `order-events` | 6 | 7 Days | `orderId` or `orderReference` |
| `wallet-events` | 3 | 7 Days | `userId` |
| `portfolio-events`| 3 | 7 Days | `userId` |
| `watchlist-events`| 3 | 7 Days | `userId` |
| `notification-events` | 3 | 3 Days | `userId` |
| `audit-events` | 3 | 30 Days | `userId` |
| `market-events` | 3 | 1 Day | `eventId` (Round-Robin) |
| `dead-letter-events` | 3 | 30 Days | `userId` |

---

## 3. Base Event Schema & Metadata

Every event is serialized to JSON and inherits from `BaseEvent`. It includes mandatory correlation, tracing, and tenant identifiers:

```json
{
  "eventId": "f784ac59-d890-4822-ae9a-a82cf91cb27f",
  "eventType": "order.placed",
  "eventVersion": "v1",
  "timestamp": "2026-06-27T16:15:32.481Z",
  "correlationId": "corr-8419",
  "userId": "d71850fc-728b-494b-bfbd-b97c2718e20f",
  "tenantId": "riseup-enterprise",
  "traceId": "trace-8419",
  "originService": "riseup-backend",
  "schemaVersion": "1.0.0"
}
```

### Trace & Correlation ID Propagation
Correlation and trace IDs are propagated in record headers. The `IdempotentConsumerService` automatically restores these headers to the Mapped Diagnostic Context (MDC) on consumer threads so that logging remains traceable end-to-end.

---

## 4. Producer Compression & Confirmations
- **Compression**: Enabled `zstd` compression (`spring.kafka.producer.compression-type=zstd`) to decrease required bandwidth.
- **Asynchronous Callbacks**: The producer maps callbacks on the `CompletableFuture<SendResult<String, Object>>` to record broker metadata (partition, offset) or log metrics.

---

## 5. Consumer Idempotency & Error Handling
- **Idempotency**: All consumers query the `processed_events` PostgreSQL tracker table before execution. If an `eventId` is already present, the event is acknowledged and ignored to prevent duplicate processing.
- **Retry Mechanism**: Transient failures are retried 3 times with exponential backoff delays (1s, 2s, 4s).
- **Dead Letter Queue (DLQ)**: Retries that exceed limits are sent to the `dead-letter-events` topic. The `DeadLetterConsumer` stores DLT exception message headers and stack traces directly in database logs.

---

## 6. Schema Evolution Guidelines

To support safe schema evolution as the platform scales:
1. **Additive Updates Only**: Always append new fields. Never delete or rename existing attributes.
2. **Nullable Fields**: Make new fields optional or provide default values so legacy consumers don't break.
3. **Event Versioning**: Increment the `eventVersion` (e.g. `v2`) if breaking changes cannot be avoided.

---

## 7. Administrative Control APIs

All endpoints require administrative rights: `@PreAuthorize("hasRole('ADMIN')")`.

- `GET /api/admin/kafka/health` - Cluster connection status and node counts.
- `GET /api/admin/kafka/topics` - Lists active topic names on the cluster.
- `GET /api/admin/kafka/consumers` - Lists registered active consumer groups.
- `GET /api/admin/kafka/statistics` - Shows success/failure counts.
- `GET /api/admin/kafka/dead-letters` - Count of dead letter entries in database logs.

---

## 8. Local Setup & Manual Verification

1. Start services:
   ```bash
   docker compose up -d kafka kafka-ui
   ```
2. Navigate to Kafka UI dashboard:
   ```
   http://localhost:8085
   ```
