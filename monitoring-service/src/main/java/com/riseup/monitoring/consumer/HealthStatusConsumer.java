package com.riseup.monitoring.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class HealthStatusConsumer {

    private static final Logger log = LoggerFactory.getLogger(HealthStatusConsumer.class);

    public HealthStatusConsumer() {
        log.info("Initialized HealthStatusConsumer for event-driven health aggregation");
    }
}
