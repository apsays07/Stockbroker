package com.riseup.monitoring.repository;

import com.riseup.monitoring.entity.MetricAggregation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface MetricAggregationRepository extends JpaRepository<MetricAggregation, Long> {
    List<MetricAggregation> findByServiceNameAndMetricKeyAndBucketStartAfter(String serviceName, String metricKey, Instant timestamp);
    void deleteByBucketStartBefore(Instant cutoff);
}
