package com.riseup.monitoring.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic monitoringAlertsTopic() {
        return TopicBuilder.name("monitoring.alerts")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic monitoringFailedDltTopic() {
        return TopicBuilder.name("monitoring.failed.dlt")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
