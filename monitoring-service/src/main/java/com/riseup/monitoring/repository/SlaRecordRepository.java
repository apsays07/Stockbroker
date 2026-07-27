package com.riseup.monitoring.repository;

import com.riseup.monitoring.entity.SlaRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface SlaRecordRepository extends JpaRepository<SlaRecord, Long> {
    List<SlaRecord> findByServiceNameOrderByPeriodStartDesc(String serviceName);
    List<SlaRecord> findByPeriodStartAfterAndPeriodEndBefore(Instant start, Instant end);
}
