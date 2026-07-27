package com.riseup.backend.monitoring.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
public class DiskHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        try {
            File path = new File(".");
            long totalSpace = path.getTotalSpace();
            long freeSpace = path.getFreeSpace();
            long usableSpace = path.getUsableSpace();

            double freePercent = totalSpace > 0 ? ((double) freeSpace / totalSpace) * 100.0 : 0.0;

            Health.Builder builder = Health.up()
                    .withDetail("totalSpaceBytes", totalSpace)
                    .withDetail("freeSpaceBytes", freeSpace)
                    .withDetail("usableSpaceBytes", usableSpace)
                    .withDetail("freeSpacePercent", freePercent);

            if (usableSpace < 50 * 1024 * 1024) {
                return builder.down().withDetail("error", "Disk space is critically low (less than 50MB remaining)").build();
            }

            return builder.build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}
