package com.riseup.trade.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.UserRegisteredEvent;
import com.riseup.trade.entity.User;
import com.riseup.trade.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class UserReplicaConsumer {

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public UserReplicaConsumer(UserRepository userRepository, ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "user.events", groupId = "${spring.kafka.consumer.group-id:trade-service-group}")
    @Transactional
    public void handleUserEvent(String message, Acknowledgment ack) {
        try {
            if (message.contains("UserRegisteredEvent") || message.contains("user.registered")) {
                UserRegisteredEvent event = objectMapper.readValue(message, UserRegisteredEvent.class);
                if (userRepository.existsById(event.getUserId())) {
                    ack.acknowledge();
                    return;
                }

                User replica = User.builder()
                        .id(event.getUserId() != null ? event.getUserId() : java.util.UUID.randomUUID())
                        .email(event.getEmail())
                        .username(event.getEmail())
                        .firstName(event.getName())
                        .lastName("")
                        .build();

                userRepository.save(replica);
                log.info("Replicated user profile in trade_db: userId={}, email={}", event.getUserId(), event.getEmail());
            }
            ack.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process user replica event: {}", ex.getMessage(), ex);
            ack.acknowledge();
        }
    }
}
