package com.riseup.backend.kafka.repository;

import com.riseup.backend.kafka.domain.OutboxEvent;
import com.riseup.backend.kafka.domain.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {

    @Query(value = "SELECT id FROM outbox_events WHERE status = 'PENDING' ORDER BY created_at ASC LIMIT :limit", nativeQuery = true)
    List<UUID> findPendingEventIds(@Param("limit") int limit);

    @Query(value = "SELECT id FROM outbox_events WHERE status = 'FAILED' AND retry_count < :maxRetries AND (next_retry_at IS NULL OR next_retry_at <= :now) ORDER BY created_at ASC LIMIT :limit", nativeQuery = true)
    List<UUID> findRetryableEventIds(@Param("maxRetries") int maxRetries, @Param("now") Instant now, @Param("limit") int limit);

    @Query(value = "SELECT * FROM outbox_events WHERE id = :id FOR UPDATE SKIP LOCKED", nativeQuery = true)
    Optional<OutboxEvent> findByIdForUpdate(@Param("id") UUID id);

    @Query(value = "SELECT * FROM outbox_events WHERE status = 'PENDING' ORDER BY created_at ASC LIMIT 1", nativeQuery = true)
    Optional<OutboxEvent> findOldestPendingEvent();

    long countByStatus(OutboxStatus status);

    @Modifying
    @Query("DELETE FROM OutboxEvent o WHERE o.status = 'PUBLISHED' AND o.publishedAt < :threshold")
    int deletePublishedOlderThan(@Param("threshold") Instant threshold);

    List<OutboxEvent> findByStatus(OutboxStatus status);
}
