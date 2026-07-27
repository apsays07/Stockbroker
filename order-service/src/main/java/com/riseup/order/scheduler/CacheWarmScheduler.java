package com.riseup.order.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CacheWarmScheduler {

    @EventListener(ApplicationReadyEvent.class)
    public void warmCache() {
        log.info("Starting order-service startup cache warming sequence...");
        // Caches (orders, open-orders) are user-scoped and initialized on demand
        log.info("Order-service cache warming completed successfully");
    }
}
