package com.riseup.monitoring.alert;

import com.riseup.monitoring.entity.AlertHistory;
import com.riseup.monitoring.entity.AlertRule;
import com.riseup.monitoring.entity.enums.AlertSeverity;
import com.riseup.monitoring.entity.enums.AlertStatus;
import com.riseup.monitoring.outbox.OutboxService;
import com.riseup.monitoring.repository.AlertHistoryRepository;
import com.riseup.monitoring.repository.AlertRuleRepository;
import com.riseup.monitoring.websocket.MonitoringWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class AlertEngine {

    private static final Logger log = LoggerFactory.getLogger(AlertEngine.class);

    private final AlertRuleRepository ruleRepository;
    private final AlertHistoryRepository historyRepository;
    private final AlertRuleEvaluator ruleEvaluator;
    private final AlertSuppressionEvaluator suppressionEvaluator;
    private final PagerDutyIntegrationProvider pagerDutyProvider;
    private final StringRedisTemplate redisTemplate;
    private final OutboxService outboxService;
    private final MonitoringWebSocketHandler webSocketHandler;

    public AlertEngine(AlertRuleRepository ruleRepository, AlertHistoryRepository historyRepository,
                       AlertRuleEvaluator ruleEvaluator, AlertSuppressionEvaluator suppressionEvaluator,
                       PagerDutyIntegrationProvider pagerDutyProvider, StringRedisTemplate redisTemplate,
                       OutboxService outboxService, MonitoringWebSocketHandler webSocketHandler) {
        this.ruleRepository = ruleRepository;
        this.historyRepository = historyRepository;
        this.ruleEvaluator = ruleEvaluator;
        this.suppressionEvaluator = suppressionEvaluator;
        this.pagerDutyProvider = pagerDutyProvider;
        this.redisTemplate = redisTemplate;
        this.outboxService = outboxService;
        this.webSocketHandler = webSocketHandler;
    }

    @Transactional
    public void evaluateMetric(String serviceName, String metricName, double value) {
        List<AlertRule> rules = ruleRepository.findByServiceNameAndIsEnabledTrue(serviceName);
        for (AlertRule rule : rules) {
            if (!rule.getMetricName().equalsIgnoreCase(metricName)) continue;

            if (ruleEvaluator.evaluateRule(rule, value)) {
                if (suppressionEvaluator.isAlertSuppressed(serviceName, rule.getRuleName())) {
                    log.info("Alert {} suppressed due to maintenance window", rule.getRuleName());
                    continue;
                }

                String redisKey = "dedup:alert:" + serviceName + ":" + rule.getRuleName();
                Boolean isNew = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", Duration.ofMinutes(5));
                if (Boolean.FALSE.equals(isNew)) {
                    log.info("Duplicate alert {} suppressed within 5-min window", rule.getRuleName());
                    continue;
                }

                AlertHistory alert = AlertHistory.builder()
                        .ruleId(rule.getId())
                        .alertName(rule.getRuleName())
                        .serviceName(serviceName)
                        .severity(rule.getSeverity())
                        .status(AlertStatus.ACTIVE)
                        .summary("Alert triggered for " + serviceName + ": " + metricName + " " + rule.getComparator() + " " + rule.getThresholdValue())
                        .triggeredAt(Instant.now())
                        .build();

                alert = historyRepository.save(alert);
                log.warn("ALERT TRIGGERED #{}: {} for service {}", alert.getId(), alert.getAlertName(), serviceName);

                if (rule.getSeverity() == AlertSeverity.CRITICAL) {
                    pagerDutyProvider.triggerPagerDutyIncident(alert);
                }

                outboxService.saveEvent("AlertHistory", alert.getId().toString(), "AlertTriggeredEvent", alert);
                webSocketHandler.broadcastHealthUpdate("/topic/alerts", alert);
            }
        }
    }
}
