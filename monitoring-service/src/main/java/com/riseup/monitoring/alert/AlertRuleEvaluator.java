package com.riseup.monitoring.alert;

import com.riseup.monitoring.entity.AlertRule;
import org.springframework.stereotype.Component;

@Component
public class AlertRuleEvaluator {

    public boolean evaluateRule(AlertRule rule, double metricValue) {
        if (rule == null || !Boolean.TRUE.equals(rule.getIsEnabled())) return false;
        String comp = rule.getComparator();
        double threshold = rule.getThresholdValue();

        return switch (comp) {
            case "GT" -> metricValue > threshold;
            case "GTE" -> metricValue >= threshold;
            case "LT" -> metricValue < threshold;
            case "LTE" -> metricValue <= threshold;
            case "EQ" -> Math.abs(metricValue - threshold) < 0.0001;
            default -> false;
        };
    }
}
