package com.riseup.backend.saga.repository;

import com.riseup.backend.saga.domain.SagaStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SagaStepRepository extends JpaRepository<SagaStep, UUID> {

    Optional<SagaStep> findBySagaIdAndStepName(String sagaId, String stepName);

    List<SagaStep> findBySagaId(String sagaId);

    void deleteByCreatedAtBefore(Instant time);
}
