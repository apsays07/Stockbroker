package com.riseup.backend.monitoring.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

@Service
public class MetricsCollectionService {

    private final Counter tradeExecutionsCounter;
    private final Counter orderRejectionsCounter;

    public MetricsCollectionService(MeterRegistry meterRegistry) {
        this.tradeExecutionsCounter = meterRegistry.counter("riseup.trades.executed.total", "type", "success");
        this.orderRejectionsCounter = meterRegistry.counter("riseup.orders.rejected.total", "reason", "insufficient_margin");
    }

    public void incrementTradeCount() {
        this.tradeExecutionsCounter.increment();
    }

    public void incrementOrderRejection() {
        this.orderRejectionsCounter.increment();
    }
}
