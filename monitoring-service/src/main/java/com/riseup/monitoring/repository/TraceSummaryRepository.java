package com.riseup.monitoring.repository;

import com.riseup.monitoring.entity.TraceSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TraceSummaryRepository extends JpaRepository<TraceSummary, Long> {
    Optional<TraceSummary> findByTraceId(String traceId);
    List<TraceSummary> findByHasErrorTrueOrderByRecordedAtDesc();
    List<TraceSummary> findByRootServiceOrderByRecordedAtDesc(String rootService);
}
