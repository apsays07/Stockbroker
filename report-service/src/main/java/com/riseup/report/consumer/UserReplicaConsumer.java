package com.riseup.report.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.report.entity.User;
import com.riseup.report.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class UserReplicaConsumer {

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public UserReplicaConsumer(UserRepository userRepository, ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "user.events", groupId = "report-service-user-group")
    public void onUserEvent(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            Map payload = objectMapper.readValue(record.value(), Map.class);
            String userIdStr = (String) payload.get("userId");
            String email = (String) payload.get("email");
            String username = (String) payload.get("username");
            String firstName = (String) payload.get("firstName");
            String lastName = (String) payload.get("lastName");

            if (userIdStr != null) {
                UUID userId = UUID.fromString(userIdStr);
                User user = userRepository.findById(userId)
                        .orElseGet(() -> User.builder().id(userId).build());

                if (email != null) user.setEmail(email);
                if (username != null) user.setUsername(username);
                if (firstName != null) user.setFirstName(firstName);
                if (lastName != null) user.setLastName(lastName);

                userRepository.save(user);
                log.info("Synced replica User profile for userId={}", userId);
            }
            ack.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to sync replica user profile", ex);
            ack.acknowledge();
        }
    }
}
