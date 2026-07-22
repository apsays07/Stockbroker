package com.riseup.backend.kafka.service;

import com.riseup.backend.kafka.event.BaseEvent;

public interface KafkaDirectPublisher {
    java.util.concurrent.CompletableFuture<org.springframework.kafka.support.SendResult<String, Object>> publish(BaseEvent event);
    void sendToDlq(BaseEvent event, String originalTopic, int retryCount, Throwable exception);
}
