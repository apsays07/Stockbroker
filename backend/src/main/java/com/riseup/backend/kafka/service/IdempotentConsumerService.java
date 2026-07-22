package com.riseup.backend.kafka.service;

import com.riseup.backend.core.util.LogMasker;
import com.riseup.backend.kafka.domain.ProcessedEvent;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.backend.kafka.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdempotentConsumerService {

    private final ProcessedEventRepository processedEventRepository;

    @Transactional
    public boolean checkAndMarkProcessed(String eventId) {
        if (processedEventRepository.existsById(eventId)) {
            log.warn("Duplicate event detected. Already processed: {}", eventId);
            return true;
        }
        processedEventRepository.saveAndFlush(ProcessedEvent.builder()
                .eventId(eventId)
                .processedAt(Instant.now())
                .build());
        return false;
    }

    public void setupMdcContext(ConsumerRecord<?, ?> record, BaseEvent event) {
        MDC.clear();

        // 1. Try extracting correlationId and traceId from payload
        String correlationId = event != null ? event.getCorrelationId() : null;
        String traceId = event != null ? event.getTraceId() : null;

        // 2. Fallback to record headers
        if (correlationId == null || correlationId.isBlank()) {
            org.apache.kafka.common.header.Header correlationHeader = record.headers().lastHeader("correlationId");
            if (correlationHeader == null) {
                correlationHeader = record.headers().lastHeader("X-Correlation-ID");
            }
            if (correlationHeader != null) {
                correlationId = new String(correlationHeader.value(), StandardCharsets.UTF_8);
            }
        }
        if (traceId == null || traceId.isBlank()) {
            org.apache.kafka.common.header.Header traceHeader = record.headers().lastHeader("traceId");
            if (traceHeader != null) {
                traceId = new String(traceHeader.value(), StandardCharsets.UTF_8);
            }
        }

        // 3. Set default if still null
        if (correlationId != null) {
            String maskedCorrelationId = LogMasker.maskMdcValue(correlationId);
            MDC.put("correlationId", maskedCorrelationId);
            MDC.put("requestId", maskedCorrelationId);
        }
        if (traceId != null) {
            String maskedTraceId = LogMasker.maskMdcValue(traceId);
            MDC.put("traceId", maskedTraceId);
        }
    }

    public void clearMdcContext() {
        MDC.clear();
    }
}

