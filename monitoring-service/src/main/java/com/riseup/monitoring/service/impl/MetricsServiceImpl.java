package com.riseup.monitoring.service.impl;

import com.riseup.monitoring.service.MetricsService;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class MetricsServiceImpl implements MetricsService {

    @Override
    public Map<String, Object> getSystemMetricsSummary() {
        return Map.of(
                "activeServices", 12,
                "overallHealth", "UP",
                "ingestionRate", "2500 metrics/sec",
                "prometheusStatus", "UP",
                "lokiStatus", "UP",
                "tempoStatus", "UP"
        );
    }
}
