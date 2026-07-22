package com.riseup.backend.monitoring.health;

import org.apache.kafka.clients.admin.*;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class KafkaHealthIndicator implements HealthIndicator {

    private final KafkaAdmin kafkaAdmin;

    public KafkaHealthIndicator(KafkaAdmin kafkaAdmin) {
        this.kafkaAdmin = kafkaAdmin;
    }

    @Override
    public Health health() {
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            DescribeClusterResult result = adminClient.describeCluster(
                    new DescribeClusterOptions().timeoutMs(3000)
            );
            String clusterId = result.clusterId().get(3, TimeUnit.SECONDS);
            int nodeCount = result.nodes().get(3, TimeUnit.SECONDS).size();

            ListTopicsResult topicsResult = adminClient.listTopics(new ListTopicsOptions().timeoutMs(2000));
            int topicCount = topicsResult.names().get(2, TimeUnit.SECONDS).size();

            ListConsumerGroupsResult groupsResult = adminClient.listConsumerGroups(new ListConsumerGroupsOptions().timeoutMs(2000));
            int consumerGroupCount = groupsResult.all().get(2, TimeUnit.SECONDS).size();

            return Health.up()
                    .withDetail("clusterId", clusterId)
                    .withDetail("nodesCount", nodeCount)
                    .withDetail("topicCount", topicCount)
                    .withDetail("consumerGroupCount", consumerGroupCount)
                    .withDetail("bootstrapServers", kafkaAdmin.getConfigurationProperties().get("bootstrap.servers"))
                    .build();
        } catch (Exception e) {
            return Health.down(e)
                    .withDetail("bootstrapServers", kafkaAdmin.getConfigurationProperties().get("bootstrap.servers"))
                    .build();
        }
    }
}
