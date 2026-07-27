package com.riseup.report.health;

import com.riseup.report.storage.StorageService;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class StorageHealthIndicator implements HealthIndicator {

    private final StorageService storageService;

    public StorageHealthIndicator(StorageService storageService) {
        this.storageService = storageService;
    }

    @Override
    public Health health() {
        boolean healthy = storageService.verifyHealth();
        if (healthy) {
            return Health.up()
                    .withDetail("storageBackend", storageService.getClass().getSimpleName())
                    .withDetail("status", "READ_WRITE_OK")
                    .build();
        }
        return Health.down()
                .withDetail("storageBackend", storageService.getClass().getSimpleName())
                .withDetail("error", "Storage backend unreachable")
                .build();
    }
}
