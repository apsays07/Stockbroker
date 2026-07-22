package com.riseup.backend.monitoring.health;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;

    public DatabaseHealthIndicator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        long startTime = System.currentTimeMillis();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            
            statement.execute("SELECT 1");
            long queryLatency = System.currentTimeMillis() - startTime;

            int active = 0;
            int idle = 0;
            int max = 0;
            int waiting = 0;
            double utilization = 0.0;

            if (dataSource instanceof HikariDataSource) {
                HikariDataSource hikari = (HikariDataSource) dataSource;
                HikariPoolMXBean poolBean = hikari.getHikariPoolMXBean();
                if (poolBean != null) {
                    active = poolBean.getActiveConnections();
                    idle = poolBean.getIdleConnections();
                    waiting = poolBean.getThreadsAwaitingConnection();
                    max = hikari.getMaximumPoolSize();
                    if (max > 0) {
                        utilization = ((double) active / max) * 100.0;
                    }
                }
            }

            return Health.up()
                    .withDetail("queryLatencyMs", queryLatency)
                    .withDetail("activeConnections", active)
                    .withDetail("idleConnections", idle)
                    .withDetail("threadsWaiting", waiting)
                    .withDetail("maxPoolSize", max)
                    .withDetail("poolUtilizationPercent", utilization)
                    .build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}
