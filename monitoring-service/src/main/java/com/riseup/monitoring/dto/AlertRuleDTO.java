package com.riseup.monitoring.dto;

import com.riseup.monitoring.entity.enums.AlertSeverity;

public class AlertRuleDTO {
    private Long id;
    private String ruleName;
    private String serviceName;
    private String metricName;
    private String comparator;
    private Double thresholdValue;
    private Integer durationSeconds;
    private AlertSeverity severity;
    private Integer version;
    private Boolean isEnabled;

    public AlertRuleDTO() {}

    public AlertRuleDTO(Long id, String ruleName, String serviceName, String metricName, String comparator,
                        Double thresholdValue, Integer durationSeconds, AlertSeverity severity, Integer version, Boolean isEnabled) {
        this.id = id;
        this.ruleName = ruleName;
        this.serviceName = serviceName;
        this.metricName = metricName;
        this.comparator = comparator;
        this.thresholdValue = thresholdValue;
        this.durationSeconds = durationSeconds;
        this.severity = severity;
        this.version = version;
        this.isEnabled = isEnabled;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public String getMetricName() { return metricName; }
    public void setMetricName(String metricName) { this.metricName = metricName; }
    public String getComparator() { return comparator; }
    public void setComparator(String comparator) { this.comparator = comparator; }
    public Double getThresholdValue() { return thresholdValue; }
    public void setThresholdValue(Double thresholdValue) { this.thresholdValue = thresholdValue; }
    public Integer getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }
    public AlertSeverity getSeverity() { return severity; }
    public void setSeverity(AlertSeverity severity) { this.severity = severity; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public Boolean getIsEnabled() { return isEnabled; }
    public void setIsEnabled(Boolean isEnabled) { this.isEnabled = isEnabled; }
}
