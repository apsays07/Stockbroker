package com.riseup.backend.kafka.consumer;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.domain.UserStatus;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.kafka.event.*;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import com.riseup.backend.notifications.domain.NotificationPreference;
import com.riseup.backend.notifications.repository.NotificationPreferenceRepository;
import com.riseup.backend.wallet.domain.Wallet;
import com.riseup.backend.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class UserKafkaConsumer {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final IdempotentConsumerService idempotencyService;

    @KafkaListener(
            topics = { "user.created", "user.verified", "user.updated", "user.preference.updated", "user.kyc.updated", "user.deleted" },
            groupId = "monolith-user-replica-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();

        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker userMarker = MarkerFactory.getMarker("USER");

        log.info(userMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"monolith-user-replica-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);

        if (value instanceof UserCreatedEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }
                handleUserCreated(event);
            } catch (Exception e) {
                log.error("Failed to process UserCreatedEvent: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else if (value instanceof UserVerifiedEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }
                handleUserVerified(event);
            } catch (Exception e) {
                log.error("Failed to process UserVerifiedEvent: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else if (value instanceof UserProfileUpdatedEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }
                handleUserProfileUpdated(event);
            } catch (Exception e) {
                log.error("Failed to process UserProfileUpdatedEvent: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else if (value instanceof UserPreferenceUpdatedEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }
                handleUserPreferenceUpdated(event);
            } catch (Exception e) {
                log.error("Failed to process UserPreferenceUpdatedEvent: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else if (value instanceof UserDeletedEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }
                handleUserDeleted(event);
            } catch (Exception e) {
                log.error("Failed to process UserDeletedEvent: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else if (value instanceof UserUpdatedEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }
                handleUserUpdated(event);
            } catch (Exception e) {
                log.error("Failed to process UserUpdatedEvent: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else if (value instanceof BaseEvent event) {
            // Acknowledge other events (e.g. KYC) idempotently
            idempotencyService.setupMdcContext(record, event);
            try {
                idempotencyService.checkAndMarkProcessed(event.getEventId());
            } finally {
                idempotencyService.clearMdcContext();
            }
        }

        ack.acknowledge();
    }

    private void handleUserCreated(UserCreatedEvent event) {
        log.info("Processing UserCreatedEvent for user: {}", event.getUserId());
        User user = userRepository.findById(event.getUserId()).orElse(null);
        if (user == null) {
            user = User.builder()
                    .id(event.getUserId())
                    .email(event.getEmail())
                    .firstName("")
                    .lastName("")
                    .phone("")
                    .enabled(event.isEnabled())
                    .isActive(false)
                    .deleted(false)
                    .status(UserStatus.valueOf(event.getStatus()))
                    .roles(new HashSet<>(event.getRoles()))
                    .build();
        } else {
            user.setEmail(event.getEmail());
            if (event.getRoles() != null) {
                user.setRoles(new HashSet<>(event.getRoles()));
            }
        }
        userRepository.save(user);
    }

    private void handleUserProfileUpdated(UserProfileUpdatedEvent event) {
        log.info("Processing UserProfileUpdatedEvent for user: {}", event.getUserId());
        User user = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User replica not found for profile update: " + event.getUserId()));
        user.setFirstName(event.getFirstName());
        user.setLastName(event.getLastName());
        user.setPhone(event.getPhone());
        userRepository.save(user);
    }

    private void handleUserPreferenceUpdated(UserPreferenceUpdatedEvent event) {
        log.info("Processing UserPreferenceUpdatedEvent for user: {}", event.getUserId());
        NotificationPreference pref = preferenceRepository.findByUserId(event.getUserId())
                .orElseGet(() -> {
                    User user = userRepository.findById(event.getUserId())
                            .orElseThrow(() -> new IllegalArgumentException("User replica not found for preferences update: " + event.getUserId()));
                    return NotificationPreference.builder().user(user).build();
                });
        pref.setEmailEnabled(event.isEmailEnabled());
        pref.setOrderNotifications(event.isOrderNotifications());
        pref.setWalletNotifications(event.isWalletNotifications());
        pref.setPortfolioNotifications(event.isPortfolioNotifications());
        pref.setPriceAlertNotifications(event.isPriceAlertNotifications());
        pref.setMarketingNotifications(event.isMarketingNotifications());
        preferenceRepository.save(pref);
    }

    private void handleUserDeleted(UserDeletedEvent event) {
        log.info("Processing UserDeletedEvent for user: {}", event.getUserId());
        User user = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User replica not found for deletion: " + event.getUserId()));
        user.setDeleted(true);
        userRepository.save(user);
    }

    private void handleUserVerified(UserVerifiedEvent event) {
        log.info("Processing UserVerifiedEvent for user: {}", event.getUserId());
        User user = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User replica not found for verification: " + event.getUserId()));

        user.setEnabled(true);
        user.setActive(true);
        userRepository.save(user);

        // Initialize Wallet if not present
        if (walletRepository.findByUserId(user.getId()).isEmpty()) {
            Wallet wallet = Wallet.builder()
                    .user(user)
                    .availableBalance(BigDecimal.ZERO)
                    .blockedBalance(BigDecimal.ZERO)
                    .build();
            walletRepository.save(wallet);
            log.info("Initialized wallet replica for verified user: {}", user.getId());
        }

        // Initialize Notification Preferences if not present
        if (preferenceRepository.findByUserId(user.getId()).isEmpty()) {
            NotificationPreference preference = NotificationPreference.builder()
                    .user(user)
                    .emailEnabled(true)
                    .orderNotifications(true)
                    .walletNotifications(true)
                    .portfolioNotifications(true)
                    .priceAlertNotifications(true)
                    .marketingNotifications(true)
                    .build();
            preferenceRepository.save(preference);
            log.info("Initialized notification preferences replica for verified user: {}", user.getId());
        }
    }

    private void handleUserUpdated(UserUpdatedEvent event) {
        log.info("Processing UserUpdatedEvent for user: {}", event.getUserId());
        User user = userRepository.findById(event.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User replica not found for update: " + event.getUserId()));

        user.setEmail(event.getEmail());
        user.setFirstName(event.getFirstName());
        user.setLastName(event.getLastName());
        user.setPhone(event.getPhone());
        user.setStatus(UserStatus.valueOf(event.getStatus()));
        user.setEnabled("ACTIVE".equals(event.getStatus()));
        user.setActive("ACTIVE".equals(event.getStatus()));
        user.setSuspensionReason(event.getSuspensionReason());
        user.setSuspendedBy(event.getSuspendedBy());
        if (event.getSuspensionReason() != null && !event.getSuspensionReason().isBlank()) {
            if (user.getSuspendedAt() == null) {
                user.setSuspendedAt(java.time.Instant.now());
            }
        } else {
            user.setSuspendedAt(null);
        }

        if (event.getRoles() != null) {
            user.setRoles(new HashSet<>(event.getRoles()));
        }

        userRepository.save(user);
    }
}
