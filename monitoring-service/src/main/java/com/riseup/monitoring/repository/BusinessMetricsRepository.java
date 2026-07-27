package com.riseup.monitoring.repository;

import com.riseup.monitoring.entity.BusinessMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface BusinessMetricsRepository extends JpaRepository<BusinessMetrics, Long> {
    List<BusinessMetrics> findByMetricCategoryOrderByRecordedAtDesc(String metricCategory);
    List<BusinessMetrics> findByMetricKeyAndRecordedAtAfter(String metricKey, Instant timestamp);
}
