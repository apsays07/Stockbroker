package com.riseup.monitoring.health;

import com.riseup.monitoring.entity.ServiceHealth;
import com.riseup.monitoring.entity.enums.HealthStatus;
import com.riseup.monitoring.repository.ServiceHealthRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ServiceHealthAggregator {

    private static final Logger log = LoggerFactory.getLogger(ServiceHealthAggregator.class);

    private final ServiceHealthRepository healthRepository;

    public ServiceHealthAggregator(ServiceHealthRepository healthRepository) {
        this.healthRepository = healthRepository;
    }

    @Transactional
    public ServiceHealth updateHealth(String serviceName, HealthStatus status, int score, String detailsJson) {
        ServiceHealth health = healthRepository.findByServiceName(serviceName)
                .orElseGet(() -> ServiceHealth.builder().serviceName(serviceName).build());

        health.setStatus(status);
        health.setHealthScore(score);
        health.setDetailsJson(detailsJson);
        health.setLastCheckAt(Instant.now());

        log.info("Updated health status for service {}: status={}, score={}", serviceName, status, score);
        return healthRepository.save(health);
    }

    public List<ServiceHealth> getAllServiceHealth() {
        return healthRepository.findAll();
    }
}
