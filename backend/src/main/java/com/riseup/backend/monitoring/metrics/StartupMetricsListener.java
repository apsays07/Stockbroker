package com.riseup.backend.monitoring.metrics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;

@Component
public class StartupMetricsListener implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger log = LoggerFactory.getLogger(StartupMetricsListener.class);

    private long startupTimeMs = -1;
    private long flywayMigrationTimeMs = 0; 
    private int beanCount = 0;
    private String[] activeProfiles;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        ApplicationContext context = event.getApplicationContext();
        
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        this.startupTimeMs = runtimeMXBean.getUptime();
        this.beanCount = context.getBeanDefinitionCount();
        this.activeProfiles = context.getEnvironment().getActiveProfiles();

        log.info("====================================================================");
        log.info("APPLICATION MONITORING DETAILED STARTUP METRICS");
        log.info("Total Startup Duration: {} ms", startupTimeMs);
        log.info("Total Spring Beans Loaded: {}", beanCount);
        log.info("Active Environment Profiles: {}", String.join(", ", activeProfiles));
        log.info("Flyway Database Migration Time: {} ms", flywayMigrationTimeMs);
        log.info("====================================================================");
    }

    public long getStartupTimeMs() {
        return startupTimeMs;
    }

    public long getFlywayMigrationTimeMs() {
        return flywayMigrationTimeMs;
    }

    public int getBeanCount() {
        return beanCount;
    }

    public String[] getActiveProfiles() {
        return activeProfiles;
    }
}
