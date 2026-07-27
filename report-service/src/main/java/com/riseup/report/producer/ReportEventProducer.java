package com.riseup.report.producer;

import com.riseup.backend.kafka.event.ReportCompletedEvent;
import com.riseup.backend.kafka.event.ReportFailedEvent;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class ReportEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final Tracer tracer;

    public ReportEventProducer(KafkaTemplate<String, Object> kafkaTemplate, Tracer tracer) {
        this.kafkaTemplate = kafkaTemplate;
        this.tracer = tracer;
    }

    public void publishReportCompleted(ReportCompletedEvent event) {
        String topic = "report.events";
        ProducerRecord<String, Object> record = new ProducerRecord<>(topic, event.getReportId(), event);

        Span currentSpan = tracer.spanBuilder("publishReportCompleted").startSpan();
        try {
            record.headers().add(new RecordHeader("traceparent", ("00-" + currentSpan.getSpanContext().getTraceId() + "-" + currentSpan.getSpanContext().getSpanId() + "-01").getBytes(StandardCharsets.UTF_8)));
            kafkaTemplate.send(record);
            log.info("Published ReportCompletedEvent for reportId={}", event.getReportId());
        } finally {
            currentSpan.end();
        }
    }

    public void publishReportFailed(ReportFailedEvent event) {
        String topic = event.getSeverity().equalsIgnoreCase("FATAL") ? "report.dlt" : "report.events";
        ProducerRecord<String, Object> record = new ProducerRecord<>(topic, event.getReportId(), event);

        Span currentSpan = tracer.spanBuilder("publishReportFailed").startSpan();
        try {
            record.headers().add(new RecordHeader("traceparent", ("00-" + currentSpan.getSpanContext().getTraceId() + "-" + currentSpan.getSpanContext().getSpanId() + "-01").getBytes(StandardCharsets.UTF_8)));
            kafkaTemplate.send(record);
            log.info("Published ReportFailedEvent for reportId={}, topic={}, severity={}", event.getReportId(), topic, event.getSeverity());
        } finally {
            currentSpan.end();
        }
    }
}
