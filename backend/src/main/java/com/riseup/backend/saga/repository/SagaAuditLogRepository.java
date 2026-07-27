package com.riseup.backend.saga.repository;

import com.riseup.backend.saga.domain.SagaAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface SagaAuditLogRepository extends JpaRepository<SagaAuditLog, UUID> {

    List<SagaAuditLog> findBySagaIdOrderByCreatedAtAsc(String sagaId);

    void deleteByCreatedAtBefore(Instant time);
}
