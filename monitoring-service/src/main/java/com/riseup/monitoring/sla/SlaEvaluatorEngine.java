package com.riseup.monitoring.sla;

import com.riseup.monitoring.entity.SlaRecord;
import com.riseup.monitoring.repository.SlaRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class SlaEvaluatorEngine {

    private static final Logger log = LoggerFactory.getLogger(SlaEvaluatorEngine.class);

    private final AvailabilityCalculator availabilityCalculator;
    private final LatencyCalculator latencyCalculator;
    private final SlaRecordRepository slaRecordRepository;

    public SlaEvaluatorEngine(AvailabilityCalculator availabilityCalculator,
                              LatencyCalculator latencyCalculator,
                              SlaRecordRepository slaRecordRepository) {
        this.availabilityCalculator = availabilityCalculator;
        this.latencyCalculator = latencyCalculator;
        this.slaRecordRepository = slaRecordRepository;
    }

    @Transactional
    public SlaRecord evaluateSla(String serviceName, long totalRequests, long errorRequests, double p95Latency, double p99Latency) {
        BigDecimal availability = availabilityCalculator.calculateAvailability(totalRequests, errorRequests);
        BigDecimal errorRate = BigDecimal.valueOf(errorRequests)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(Math.max(1, totalRequests)), 3, RoundingMode.HALF_UP);

        boolean slaMet = availability.compareTo(new BigDecimal("99.900")) >= 0 && p95Latency <= 500.0;

        Instant end = Instant.now();
        Instant start = end.minus(1, ChronoUnit.HOURS);

        SlaRecord record = SlaRecord.builder()
                .serviceName(serviceName)
                .periodStart(start)
                .periodEnd(end)
                .availabilityPct(availability)
                .p95LatencyMs(p95Latency)
                .p99LatencyMs(p99Latency)
                .errorRatePct(errorRate)
                .slaMet(slaMet)
                .build();

        log.info("Evaluated SLA for {}: availability={}%, p95={}ms, slaMet={}", serviceName, availability, p95Latency, slaMet);
        return slaRecordRepository.save(record);
    }
}
