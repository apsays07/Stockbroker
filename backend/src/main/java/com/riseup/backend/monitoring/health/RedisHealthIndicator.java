package com.riseup.backend.monitoring.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
public class RedisHealthIndicator implements HealthIndicator {

    private final RedisConnectionFactory connectionFactory;

    public RedisHealthIndicator(RedisConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public Health health() {
        try (RedisConnection connection = connectionFactory.getConnection()) {
            String pingResponse = connection.ping();
            Properties info = connection.info();
            
            String version = "unknown";
            String usedMemory = "0";
            String connectedClients = "0";
            
            if (info != null) {
                version = info.getProperty("redis_version", "unknown");
                usedMemory = info.getProperty("used_memory", "0");
                connectedClients = info.getProperty("connected_clients", "0");
            }

            return Health.up()
                    .withDetail("ping", pingResponse)
                    .withDetail("redisVersion", version)
                    .withDetail("usedMemoryBytes", usedMemory)
                    .withDetail("connectedClients", connectedClients)
                    .build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}
