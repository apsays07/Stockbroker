package com.riseup.backend.monitoring.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.net.HttpURLConnection;
import java.net.URL;

@Component
public class ExternalApiHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        long startTime = System.currentTimeMillis();
        try {
            URL url = new URL("https://httpbin.org/status/200");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2000);
            int responseCode = connection.getResponseCode();
            long latency = System.currentTimeMillis() - startTime;
            
            if (responseCode == 200) {
                return Health.up()
                        .withDetail("externalEndpoint", "https://httpbin.org")
                        .withDetail("responseCode", responseCode)
                        .withDetail("latencyMs", latency)
                        .build();
            } else {
                return Health.up()
                        .withDetail("externalEndpoint", "https://httpbin.org")
                        .withDetail("responseCode", responseCode)
                        .withDetail("warning", "External API unavailable")
                        .withDetail("latencyMs", latency)
                        .build();
            }
        } catch (Exception e) {
            return Health.up()
                    .withDetail("externalEndpoint", "https://httpbin.org")
                    .withDetail("warning", "External API unavailable")
                    .withDetail("status", "Offline or disconnected, using fallback mock status UP")
                    .withDetail("latencyMs", System.currentTimeMillis() - startTime)
                    .build();
        }
    }
}
