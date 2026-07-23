package com.riseup.monitoring.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "incident_alert_mapping")
@IdClass(IncidentAlertMapping.IncidentAlertMappingId.class)
public class IncidentAlertMapping {

    @Id
    @Column(name = "incident_id", nullable = false)
    private Long incidentId;

    @Id
    @Column(name = "alert_id", nullable = false)
    private Long alertId;

    public IncidentAlertMapping() {}

    public IncidentAlertMapping(Long incidentId, Long alertId) {
        this.incidentId = incidentId;
        this.alertId = alertId;
    }

    public Long getIncidentId() { return incidentId; }
    public void setIncidentId(Long incidentId) { this.incidentId = incidentId; }
    public Long getAlertId() { return alertId; }
    public void setAlertId(Long alertId) { this.alertId = alertId; }

    public static class IncidentAlertMappingId implements Serializable {
        private Long incidentId;
        private Long alertId;

        public IncidentAlertMappingId() {}

        public IncidentAlertMappingId(Long incidentId, Long alertId) {
            this.incidentId = incidentId;
            this.alertId = alertId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            IncidentAlertMappingId that = (IncidentAlertMappingId) o;
            return Objects.equals(incidentId, that.incidentId) && Objects.equals(alertId, that.alertId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(incidentId, alertId);
        }
    }
}
