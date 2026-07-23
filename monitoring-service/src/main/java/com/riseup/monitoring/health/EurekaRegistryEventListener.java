package com.riseup.monitoring.health;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EurekaRegistryEventListener {

    private static final Logger log = LoggerFactory.getLogger(EurekaRegistryEventListener.class);

    @EventListener
    public void handleEurekaEvent(Object event) {
        log.info("Received Eureka Instance State Transition Event: {}", event.getClass().getSimpleName());
    }
}
