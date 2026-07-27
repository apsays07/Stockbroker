package com.riseup.backend.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.util.backoff.ExponentialBackOff;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@Slf4j
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id:riseup-group}")
    private String groupId;

    @Value("${spring.kafka.listener.concurrency:3}")
    private int concurrency;

    @Value("${spring.kafka.listener.auto-startup:true}")
    private boolean autoStartup;

    @Value("${kafka.retry.max-attempts:3}")
    private int maxAttempts;

    @Value("${kafka.retry.initial-delay:1000}")
    private long initialDelay;

    @Value("${kafka.retry.multiplier:2.0}")
    private double multiplier;

    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new KafkaAdmin(configs);
    }

    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        configProps.put(ProducerConfig.ACKS_CONFIG, "all");
        configProps.put(ProducerConfig.RETRIES_CONFIG, 5);
        configProps.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        configProps.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "lz4");
        configProps.put(ProducerConfig.LINGER_MS_CONFIG, 10);
        configProps.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        configProps.put(ProducerConfig.INTERCEPTOR_CLASSES_CONFIG, KafkaMdcProducerInterceptor.class.getName());
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        KafkaTemplate<String, Object> template = new KafkaTemplate<>(producerFactory());
        template.setObservationEnabled(true);
        return template;
    }

    @Bean
    public ConsumerFactory<String, Object> consumerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        configProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        configProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        configProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);

        JsonDeserializer<Object> jsonDeserializer = new JsonDeserializer<>();
        jsonDeserializer.addTrustedPackages("com.riseup.backend.kafka.event");

        return new DefaultKafkaConsumerFactory<>(configProps, new StringDeserializer(), jsonDeserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            KafkaTemplate<String, Object> kafkaTemplate) {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        factory.setConcurrency(concurrency);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL);
        factory.getContainerProperties().setObservationEnabled(true);
        factory.setAutoStartup(autoStartup);

        factory.setRecordInterceptor(new org.springframework.kafka.listener.RecordInterceptor<String, Object>() {
            @Override
            public org.apache.kafka.clients.consumer.ConsumerRecord<String, Object> intercept(
                    org.apache.kafka.clients.consumer.ConsumerRecord<String, Object> record,
                    org.apache.kafka.clients.consumer.Consumer<String, Object> consumer) {
                org.apache.kafka.common.header.Header correlationHeader = record.headers().lastHeader("X-Correlation-ID");
                if (correlationHeader != null) {
                    String correlationId = new String(correlationHeader.value(), java.nio.charset.StandardCharsets.UTF_8);
                    org.slf4j.MDC.put("correlationId", correlationId);
                    org.slf4j.MDC.put("requestId", correlationId);
                }
                return record;
            }

            @Override
            public void success(
                    org.apache.kafka.clients.consumer.ConsumerRecord<String, Object> record,
                    org.apache.kafka.clients.consumer.Consumer<String, Object> consumer) {
                org.slf4j.MDC.remove("correlationId");
                org.slf4j.MDC.remove("requestId");
            }

            @Override
            public void failure(
                    org.apache.kafka.clients.consumer.ConsumerRecord<String, Object> record,
                    Exception exception,
                    org.apache.kafka.clients.consumer.Consumer<String, Object> consumer) {
                org.slf4j.MDC.remove("correlationId");
                org.slf4j.MDC.remove("requestId");
            }
        });
        
        // Configure exponential backoff error handling and DLT recovery
        ExponentialBackOff backOff = new ExponentialBackOff();
        backOff.setInitialInterval(initialDelay);
        backOff.setMultiplier(multiplier);
        backOff.setMaxInterval(initialDelay * (long) Math.pow(multiplier, maxAttempts));

        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (record, exception) -> {
                    String topic = record.topic();
                    log.error("Event failed after retries. Moving to DLT. Topic={}, Partition={}, Offset={}",
                            topic, record.partition(), record.offset(), exception);
                    if ("user-events".equals(topic)) {
                        return new TopicPartition("user-events-dlt", -1);
                    }
                    return new TopicPartition("dead-letter-events", -1);
                });

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);
        factory.setCommonErrorHandler(errorHandler);

        return factory;
    }
}
