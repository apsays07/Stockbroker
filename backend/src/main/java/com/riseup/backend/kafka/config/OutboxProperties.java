package com.riseup.backend.kafka.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("app.outbox")
@Data
public class OutboxProperties {
    private int batchSize = 100;
    private int maxRetries = 5;
    private int retryDelaySeconds = 30;
    private int cleanupDays = 30;
    private long publisherIntervalMs = 5000;
    private String cleanupCron = "0 0 2 * * *";
}
