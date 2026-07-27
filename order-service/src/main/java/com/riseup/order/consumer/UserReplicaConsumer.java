package com.riseup.order.consumer;

import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.backend.kafka.event.UserCreatedEvent;
import com.riseup.backend.kafka.event.UserDeletedEvent;
import com.riseup.backend.kafka.event.UserUpdatedEvent;
import com.riseup.order.entity.User;
import com.riseup.order.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class UserReplicaConsumer {

    private final UserRepository userRepository;

    @KafkaListener(
            topics = "${kafka.topic.user.created:user.created}",
            groupId = "order-service-user-replica-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        log.info("UserReplicaConsumer: received record from topic={}, value={}", record.topic(), value.getClass().getSimpleName());

        try {
            if (value instanceof UserCreatedEvent event) {
                User user = User.builder()
                        .id(event.getUserId())
                        .email(event.getEmail())
                        .enabled(true)
                        .build();
                userRepository.save(user);
                log.info("Successfully replicated user creation for id={}", event.getUserId());
            } else if (value instanceof UserUpdatedEvent event) {
                Optional<User> userOpt = userRepository.findById(event.getUserId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    user.setEmail(event.getEmail());
                    userRepository.save(user);
                    log.info("Successfully replicated user update for id={}", event.getUserId());
                }
            } else if (value instanceof UserDeletedEvent event) {
                userRepository.deleteById(event.getUserId());
                log.info("Successfully replicated user deletion for id={}", event.getUserId());
            }
        } catch (Exception e) {
            log.error("Failed to process user replica event", e);
        } finally {
            ack.acknowledge();
        }
    }
}
