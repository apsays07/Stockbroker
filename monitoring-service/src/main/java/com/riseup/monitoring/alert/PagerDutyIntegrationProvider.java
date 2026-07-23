package com.riseup.monitoring.alert;

import com.riseup.monitoring.entity.AlertHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PagerDutyIntegrationProvider {

    private static final Logger log = LoggerFactory.getLogger(PagerDutyIntegrationProvider.class);

    public void triggerPagerDutyIncident(AlertHistory alert) {
        log.info("Triggering PagerDuty Phone/SMS Escalation Incident for CRITICAL alert: #{} - {}", alert.getId(), alert.getAlertName());
    }
}
