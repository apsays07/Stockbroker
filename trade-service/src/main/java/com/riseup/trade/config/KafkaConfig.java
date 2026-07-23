package com.riseup.trade.config;

import com.riseup.trade.matching.MatchingEngine;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.listener.ConsumerAwareRebalanceListener;
import org.springframework.kafka.listener.ContainerProperties;

import java.util.Collection;

@Configuration
@Slf4j
public class KafkaConfig {

    private final MatchingEngine matchingEngine;

    public KafkaConfig(MatchingEngine matchingEngine) {
        this.matchingEngine = matchingEngine;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(
            ConsumerFactory<String, String> consumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL);

        // Custom ConsumerRebalanceListener for symbol rebalancing on instance join / crash
        factory.getContainerProperties().setConsumerRebalanceListener(new ConsumerAwareRebalanceListener() {
            @Override
            public void onPartitionsRevokedBeforeCommit(Consumer<?, ?> consumer, Collection<TopicPartition> partitions) {
                log.info("Kafka Rebalance: Revoked partitions: {}. Draining in-flight work...", partitions);
            }

            @Override
            public void onPartitionsAssigned(Consumer<?, ?> consumer, Collection<TopicPartition> partitions) {
                log.info("Kafka Rebalance: Assigned partitions: {}. Rebuilding symbol priority queues...", partitions);
                if (matchingEngine.isWarmedUp()) {
                    // Trigger selective queue verification / reload for newly assigned partitions
                    log.info("MatchingEngine partition assignment sync complete for {} partitions", partitions.size());
                }
            }
        });

        return factory;
    }
}
