package com.riseup.monitoring.sla;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LatencyCalculator {

    public double calculatePercentile(List<Double> latencies, double percentile) {
        if (latencies == null || latencies.isEmpty()) return 0.0;
        List<Double> sorted = latencies.stream().sorted().toList();
        int index = (int) Math.ceil((percentile / 100.0) * sorted.size()) - 1;
        index = Math.max(0, Math.min(index, sorted.size() - 1));
        return sorted.get(index);
    }
}
