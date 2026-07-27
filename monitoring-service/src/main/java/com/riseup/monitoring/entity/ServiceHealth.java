package com.riseup.monitoring.entity;

import com.riseup.monitoring.entity.enums.HealthStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "service_health")
public class ServiceHealth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "service_name", nullable = false, unique = true, length = 100)
    private String serviceName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HealthStatus status = HealthStatus.UP;

    @Column(name = "health_score", nullable = false)
    private Integer healthScore = 100;

    @Column(name = "details_json", columnDefinition = "TEXT")
    private String detailsJson;

    @Column(name = "last_check_at", nullable = false)
    private Instant lastCheckAt = Instant.now();

    public ServiceHealth() {}

    public ServiceHealth(Long id, String tenantId, String serviceName, HealthStatus status, Integer healthScore,
                         String detailsJson, Instant lastCheckAt) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.serviceName = serviceName;
        this.status = status != null ? status : HealthStatus.UP;
        this.healthScore = healthScore != null ? healthScore : 100;
        this.detailsJson = detailsJson;
        this.lastCheckAt = lastCheckAt != null ? lastCheckAt : Instant.now();
    }

    public static ServiceHealthBuilder builder() {
        return new ServiceHealthBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public HealthStatus getStatus() { return status; }
    public void setStatus(HealthStatus status) { this.status = status; }
    public Integer getHealthScore() { return healthScore; }
    public void setHealthScore(Integer healthScore) { this.healthScore = healthScore; }
    public String getDetailsJson() { return detailsJson; }
    public void setDetailsJson(String detailsJson) { this.detailsJson = detailsJson; }
    public Instant getLastCheckAt() { return lastCheckAt; }
    public void setLastCheckAt(Instant lastCheckAt) { this.lastCheckAt = lastCheckAt; }

    public static class ServiceHealthBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String serviceName;
        private HealthStatus status = HealthStatus.UP;
        private Integer healthScore = 100;
        private String detailsJson;
        private Instant lastCheckAt = Instant.now();

        ServiceHealthBuilder() {}

        public ServiceHealthBuilder id(Long id) { this.id = id; return this; }
        public ServiceHealthBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public ServiceHealthBuilder serviceName(String serviceName) { this.serviceName = serviceName; return this; }
        public ServiceHealthBuilder status(HealthStatus status) { this.status = status; return this; }
        public ServiceHealthBuilder healthScore(Integer healthScore) { this.healthScore = healthScore; return this; }
        public ServiceHealthBuilder detailsJson(String detailsJson) { this.detailsJson = detailsJson; return this; }
        public ServiceHealthBuilder lastCheckAt(Instant lastCheckAt) { this.lastCheckAt = lastCheckAt; return this; }

        public ServiceHealth build() {
            return new ServiceHealth(id, tenantId, serviceName, status, healthScore, detailsJson, lastCheckAt);
        }
    }
}
