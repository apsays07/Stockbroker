package com.riseup.monitoring.alert;

import com.riseup.monitoring.entity.AlertHistory;
import com.riseup.monitoring.entity.AlertRule;
import com.riseup.monitoring.entity.enums.AlertSeverity;
import com.riseup.monitoring.outbox.OutboxService;
import com.riseup.monitoring.repository.AlertHistoryRepository;
import com.riseup.monitoring.repository.AlertRuleRepository;
import com.riseup.monitoring.websocket.MonitoringWebSocketHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AlertEngineTests {

    @Mock
    private AlertRuleRepository ruleRepository;

    @Mock
    private AlertHistoryRepository historyRepository;

    @Mock
    private AlertRuleEvaluator ruleEvaluator;

    @Mock
    private AlertSuppressionEvaluator suppressionEvaluator;

    @Mock
    private PagerDutyIntegrationProvider pagerDutyProvider;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private OutboxService outboxService;

    @Mock
    private MonitoringWebSocketHandler webSocketHandler;

    @InjectMocks
    private AlertEngine alertEngine;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void testAlertEngineTriggerCriticalAlert() {
        AlertRule rule = AlertRule.builder()
                .id(10L)
                .ruleName("HighErrorRate")
                .serviceName("order-service")
                .metricName("http.server.requests.5xx")
                .comparator("GT")
                .thresholdValue(5.0)
                .severity(AlertSeverity.CRITICAL)
                .isEnabled(true)
                .build();

        when(ruleRepository.findByServiceNameAndIsEnabledTrue("order-service")).thenReturn(List.of(rule));
        when(ruleEvaluator.evaluateRule(rule, 10.0)).thenReturn(true);
        when(suppressionEvaluator.isAlertSuppressed("order-service", "HighErrorRate")).thenReturn(false);
        when(valueOperations.setIfAbsent(anyString(), eq("1"), any(Duration.class))).thenReturn(true);

        AlertHistory mockAlert = AlertHistory.builder()
                .id(100L)
                .alertName("HighErrorRate")
                .serviceName("order-service")
                .severity(AlertSeverity.CRITICAL)
                .build();
        when(historyRepository.save(any(AlertHistory.class))).thenReturn(mockAlert);

        alertEngine.evaluateMetric("order-service", "http.server.requests.5xx", 10.0);

        verify(pagerDutyProvider, times(1)).triggerPagerDutyIncident(any(AlertHistory.class));
        verify(outboxService, times(1)).saveEvent(eq("AlertHistory"), eq("100"), eq("AlertTriggeredEvent"), any());
    }
}
