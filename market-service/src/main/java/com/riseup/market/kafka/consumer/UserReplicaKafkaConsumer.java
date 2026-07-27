package com.riseup.market.kafka.consumer;

import com.riseup.backend.kafka.event.*;
import com.riseup.market.entity.ProcessedEvent;
import com.riseup.market.entity.User;
import com.riseup.market.repository.ProcessedEventRepository;
import com.riseup.market.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserReplicaKafkaConsumer {

    private final UserRepository userRepository;
    private final ProcessedEventRepository processedEventRepository;

    @KafkaListener(
            topics = { "user.created", "user.verified", "user.updated", "user.preference.updated", "user.kyc.updated", "user.deleted" },
            groupId = "market-service-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    @Transactional
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        if (!(value instanceof BaseEvent event)) {
            log.warn("Received unknown event type: {}", value);
            ack.acknowledge();
            return;
        }

        setupMdcContext(record, event);
        log.info("Processing user event: Topic={}, EventId={}, UserId={}", record.topic(), event.getEventId(), event.getUserId());

        try {
            // 1. Consumer Idempotency check
            if (processedEventRepository.existsById(event.getEventId())) {
                log.warn("Duplicate event detected. Already processed: eventId={}", event.getEventId());
                ack.acknowledge();
                return;
            }

            // 2. Process domain event
            boolean processed = handleEvent(event);

            // 3. Mark event processed in database (LWW & Idempotency)
            if (processed) {
                processedEventRepository.save(ProcessedEvent.builder()
                        .eventId(event.getEventId())
                        .processedAt(Instant.now())
                        .build());
            }

        } catch (Exception e) {
            log.error("Failed to process eventId={}", event.getEventId(), e);
            throw e; // trigger retry / DLT routing
        } finally {
            MDC.clear();
        }

        ack.acknowledge();
    }

    private boolean handleEvent(BaseEvent event) {
        if (event instanceof UserCreatedEvent createdEvent) {
            handleUserCreated(createdEvent);
            return true;
        } else if (event instanceof UserVerifiedEvent verifiedEvent) {
            handleUserVerified(verifiedEvent);
            return true;
        } else if (event instanceof UserDeletedEvent deletedEvent) {
            handleUserDeleted(deletedEvent);
            return true;
        } else if (event instanceof UserUpdatedEvent updatedEvent) {
            handleUserUpdated(updatedEvent);
            return true;
        } else if (event instanceof UserProfileUpdatedEvent profileEvent) {
            handleUserProfileUpdated(profileEvent);
            return true;
        } else if (event instanceof UserPreferenceUpdatedEvent || event instanceof UserKycUpdatedEvent) {
            log.debug("Acknowledged user preference/KYC event idempotently, no replica sync required: eventId={}", event.getEventId());
            return true;
        }
        return false;
    }

    private void handleUserCreated(UserCreatedEvent event) {
        log.info("Creating user replica for: {}", event.getUserId());
        User user = userRepository.findById(event.getUserId()).orElse(null);
        if (user == null) {
            user = User.builder()
                    .id(event.getUserId())
                    .email(event.getEmail())
                    .enabled(event.isEnabled())
                    .build();
        } else {
            user.setEmail(event.getEmail());
            user.setEnabled(event.isEnabled());
        }
        userRepository.save(user);
    }

    private void handleUserVerified(UserVerifiedEvent event) {
        log.info("Verifying user replica for: {}", event.getUserId());
        User user = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User replica not found for verification: " + event.getUserId()));
        user.setEnabled(true);
        userRepository.save(user);
    }

    private void handleUserDeleted(UserDeletedEvent event) {
        log.info("Deleting user replica for: {}", event.getUserId());
        userRepository.deleteById(event.getUserId());
    }

    private void handleUserUpdated(UserUpdatedEvent event) {
        log.info("Updating user replica for: {}", event.getUserId());
        User user = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User replica not found for update: " + event.getUserId()));
        user.setEmail(event.getEmail());
        user.setEnabled("ACTIVE".equalsIgnoreCase(event.getStatus()));
        userRepository.save(user);
    }

    private void handleUserProfileUpdated(UserProfileUpdatedEvent event) {
        log.info("Profile update user replica sync for: {}", event.getUserId());
        User user = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User replica not found for profile update: " + event.getUserId()));
        user.setEmail(event.getEmail());
        userRepository.save(user);
    }

    private void setupMdcContext(ConsumerRecord<?, ?> record, BaseEvent event) {
        MDC.clear();
        String correlationId = event.getCorrelationId();
        String traceId = event.getTraceId();

        if (correlationId == null || correlationId.isBlank()) {
            org.apache.kafka.common.header.Header correlationHeader = record.headers().lastHeader("correlationId");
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

        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
            MDC.put("requestId", correlationId);
        }
        if (traceId != null) {
            MDC.put("traceId", traceId);
        }
    }
}
