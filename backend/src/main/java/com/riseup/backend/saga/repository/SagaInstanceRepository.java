package com.riseup.backend.saga.repository;

import com.riseup.backend.saga.domain.SagaInstance;
import com.riseup.backend.saga.domain.SagaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SagaInstanceRepository extends JpaRepository<SagaInstance, UUID> {

    Optional<SagaInstance> findBySagaId(String sagaId);

    Optional<SagaInstance> findByOrderId(Long orderId);

    List<SagaInstance> findByStatusIn(Collection<SagaStatus> statuses);

    long countByStatusIn(Collection<SagaStatus> statuses);

    List<SagaInstance> findByStatus(SagaStatus status);

    List<SagaInstance> findByStatusAndStartedAtBefore(SagaStatus status, Instant time);

    List<SagaInstance> findByStatusInAndStartedAtBefore(Collection<SagaStatus> statuses, Instant time);

    void deleteByCompletedAtBefore(Instant time);
}
