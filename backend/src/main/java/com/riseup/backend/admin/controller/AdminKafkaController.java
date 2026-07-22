package com.riseup.backend.admin.controller;

import com.riseup.backend.audit.repository.AuditLogRepository;
import com.riseup.backend.core.dto.ApiResponse;
import io.micrometer.core.instrument.MeterRegistry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ConsumerGroupListing;
import org.apache.kafka.clients.admin.DescribeClusterOptions;
import org.apache.kafka.clients.admin.DescribeClusterResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/kafka")
@Tag(name = "Admin Kafka Management", description = "Endpoints for monitoring and managing Apache Kafka broker clusters and events")
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class AdminKafkaController {

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    private final KafkaAdmin kafkaAdmin;
    private final MeterRegistry meterRegistry;
    private final AuditLogRepository auditLogRepository;

    public AdminKafkaController(
            Optional<KafkaAdmin> kafkaAdmin,
            MeterRegistry meterRegistry,
            AuditLogRepository auditLogRepository) {
        this.kafkaAdmin = kafkaAdmin.orElse(null);
        this.meterRegistry = meterRegistry;
        this.auditLogRepository = auditLogRepository;
    }

    private void checkKafkaEnabled() {
        if (!kafkaEnabled || kafkaAdmin == null) {
            throw new IllegalStateException("Kafka is disabled in this environment.");
        }
    }

    @GetMapping("/health")
    @Operation(summary = "Get Kafka Health Status", description = "Exposes connection status, cluster ID, and active brokers details")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHealth() {
        if (!kafkaEnabled || kafkaAdmin == null) {
            Map<String, Object> details = new HashMap<>();
            details.put("status", "DISABLED");
            details.put("message", "Kafka is disabled by configuration (app.kafka.enabled=false)");
            return ResponseEntity.ok(ApiResponse.success(details, "Kafka is disabled."));
        }
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            DescribeClusterResult result = adminClient.describeCluster(new DescribeClusterOptions().timeoutMs(3000));
            Map<String, Object> details = new HashMap<>();
            details.put("status", "UP");
            details.put("clusterId", result.clusterId().get());
            details.put("nodesCount", result.nodes().get().size());
            details.put("bootstrapServers", kafkaAdmin.getConfigurationProperties().get("bootstrap.servers"));
            return ResponseEntity.ok(ApiResponse.success(details, "Kafka health retrieved successfully."));
        } catch (Exception e) {
            Map<String, Object> details = new HashMap<>();
            details.put("status", "DOWN");
            details.put("error", e.getMessage());
            details.put("bootstrapServers", kafkaAdmin.getConfigurationProperties().get("bootstrap.servers"));
            return ResponseEntity.ok(ApiResponse.success(details, "Kafka health is DOWN."));
        }
    }

    @GetMapping("/topics")
    @Operation(summary = "List Provisioned Kafka Topics", description = "Retrieves a set of all active topic names on the broker")
    public ResponseEntity<ApiResponse<Set<String>>> getTopics() {
        checkKafkaEnabled();
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            Set<String> topics = adminClient.listTopics().names().get();
            return ResponseEntity.ok(ApiResponse.success(topics, "Active topics retrieved."));
        } catch (Exception e) {
            log.error("Failed to list Kafka topics", e);
            throw new RuntimeException("Failed to list topics: " + e.getMessage(), e);
        }
    }

    @GetMapping("/consumers")
    @Operation(summary = "List Active Consumer Groups", description = "Retrieves a set of all active consumer group names")
    public ResponseEntity<ApiResponse<List<String>>> getConsumers() {
        checkKafkaEnabled();
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            List<String> groups = adminClient.listConsumerGroups().all().get().stream()
                    .map(ConsumerGroupListing::groupId)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(ApiResponse.success(groups, "Active consumer groups retrieved."));
        } catch (Exception e) {
            log.error("Failed to list consumer groups", e);
            throw new RuntimeException("Failed to list consumers: " + e.getMessage(), e);
        }
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get Kafka Metrics & Statistics", description = "Exposes aggregate publish success, failure, and consumer throughput metrics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        double published = getCounterValue("kafka.published.success");
        double failed = getCounterValue("kafka.published.failure");
        
        stats.put("eventsPublished", published);
        stats.put("publishFailures", failed);
        stats.put("deadLetterCount", auditLogRepository.countByDescription("Dead Letter Topic Recovery"));
        
        return ResponseEntity.ok(ApiResponse.success(stats, "Kafka metrics compiled successfully."));
    }

    @GetMapping("/dead-letters")
    @Operation(summary = "Get Dead-Letter Queue Counts", description = "Retrieves total count of recovered dead-letter events in audit trails")
    public ResponseEntity<ApiResponse<Long>> getDeadLettersCount() {
        long dltCount = auditLogRepository.countByDescription("Dead Letter Topic Recovery");
        return ResponseEntity.ok(ApiResponse.success(dltCount, "Dead-letter count retrieved."));
    }

    private double getCounterValue(String name) {
        try {
            return meterRegistry.counter(name).count();
        } catch (Exception e) {
            return 0.0;
        }
    }
}
