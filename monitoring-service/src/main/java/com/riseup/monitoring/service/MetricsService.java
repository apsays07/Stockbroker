package com.riseup.monitoring.service;

import java.util.Map;

public interface MetricsService {
    Map<String, Object> getSystemMetricsSummary();
}
