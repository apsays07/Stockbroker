package com.riseup.monitoring.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EurekaEventListenerConfig {
    private static final Logger log = LoggerFactory.getLogger(EurekaEventListenerConfig.class);

    public EurekaEventListenerConfig() {
        log.info("Initialized Eureka Instance Event Listener Configuration for monitoring-service");
    }
}
