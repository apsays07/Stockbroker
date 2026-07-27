package com.riseup.auth.service;

import com.riseup.backend.kafka.event.BaseEvent;
import org.springframework.kafka.support.SendResult;
import java.util.concurrent.CompletableFuture;

public interface KafkaDirectPublisher {
    CompletableFuture<SendResult<String, Object>> publish(BaseEvent event);
    void sendToDlq(BaseEvent event, String originalTopic, int retryCount, Throwable exception);
}
