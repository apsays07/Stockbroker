package com.riseup.monitoring.entity;

import com.riseup.monitoring.entity.enums.AlertSeverity;
import jakarta.persistence.*;

@Entity
@Table(name = "alert_rules")
public class AlertRule extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "rule_name", nullable = false, unique = true, length = 150)
    private String ruleName;

    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    @Column(name = "metric_name", nullable = false, length = 150)
    private String metricName;

    @Column(nullable = false, length = 10)
    private String comparator;

    @Column(name = "threshold_value", nullable = false)
    private Double thresholdValue;

    @Column(name = "duration_seconds", nullable = false)
    private Integer durationSeconds = 300;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertSeverity severity;

    @Column(nullable = false)
    private Integer version = 1;

    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled = true;

    public AlertRule() {}

    public AlertRule(Long id, String tenantId, String ruleName, String serviceName, String metricName,
                     String comparator, Double thresholdValue, Integer durationSeconds, AlertSeverity severity,
                     Integer version, Boolean isEnabled) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.ruleName = ruleName;
        this.serviceName = serviceName;
        this.metricName = metricName;
        this.comparator = comparator;
        this.thresholdValue = thresholdValue;
        this.durationSeconds = durationSeconds != null ? durationSeconds : 300;
        this.severity = severity;
        this.version = version != null ? version : 1;
        this.isEnabled = isEnabled != null ? isEnabled : true;
    }

    public static AlertRuleBuilder builder() {
        return new AlertRuleBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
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

    public static class AlertRuleBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String ruleName;
        private String serviceName;
        private String metricName;
        private String comparator;
        private Double thresholdValue;
        private Integer durationSeconds = 300;
        private AlertSeverity severity;
        private Integer version = 1;
        private Boolean isEnabled = true;

        AlertRuleBuilder() {}

        public AlertRuleBuilder id(Long id) { this.id = id; return this; }
        public AlertRuleBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public AlertRuleBuilder ruleName(String ruleName) { this.ruleName = ruleName; return this; }
        public AlertRuleBuilder serviceName(String serviceName) { this.serviceName = serviceName; return this; }
        public AlertRuleBuilder metricName(String metricName) { this.metricName = metricName; return this; }
        public AlertRuleBuilder comparator(String comparator) { this.comparator = comparator; return this; }
        public AlertRuleBuilder thresholdValue(Double thresholdValue) { this.thresholdValue = thresholdValue; return this; }
        public AlertRuleBuilder durationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; return this; }
        public AlertRuleBuilder severity(AlertSeverity severity) { this.severity = severity; return this; }
        public AlertRuleBuilder version(Integer version) { this.version = version; return this; }
        public AlertRuleBuilder isEnabled(Boolean isEnabled) { this.isEnabled = isEnabled; return this; }

        public AlertRule build() {
            return new AlertRule(id, tenantId, ruleName, serviceName, metricName, comparator, thresholdValue, durationSeconds, severity, version, isEnabled);
        }
    }
}
