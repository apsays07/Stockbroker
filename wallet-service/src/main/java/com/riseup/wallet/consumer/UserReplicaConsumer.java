package com.riseup.wallet.consumer;

import com.riseup.backend.kafka.event.UserCreatedEvent;
import com.riseup.backend.kafka.event.UserUpdatedEvent;
import com.riseup.backend.kafka.event.UserDeletedEvent;
import com.riseup.wallet.entity.User;
import com.riseup.wallet.entity.Wallet;
import com.riseup.wallet.repository.UserRepository;
import com.riseup.wallet.repository.WalletRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Slf4j
public class UserReplicaConsumer {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;

    public UserReplicaConsumer(UserRepository userRepository, WalletRepository walletRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
    }

    @KafkaListener(
            topics = "user.events",
            groupId = "riseup-wallet-user-group",
            concurrency = "2"
    )
    @Transactional
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object event = record.value();
        log.info("Wallet Service User Consumer: Received event type={}", event.getClass().getSimpleName());

        if (event instanceof UserCreatedEvent userEvent) {
            handleUserCreated(userEvent);
        } else if (event instanceof UserUpdatedEvent userEvent) {
            handleUserUpdated(userEvent);
        } else if (event instanceof UserDeletedEvent userEvent) {
            handleUserDeleted(userEvent);
        }

        ack.acknowledge();
    }

    private void handleUserCreated(UserCreatedEvent event) {
        if (userRepository.existsById(event.getUserId())) {
            log.info("User {} already replicated, skipping user creation.", event.getUserId());
            return;
        }

        User user = User.builder()
                .id(event.getUserId())
                .email(event.getEmail())
                .username(event.getEmail())
                .firstName("")
                .lastName("")
                .build();
        User savedUser = userRepository.save(user);

        // Auto-create a wallet for every replicated user with 0.0000 balance!
        Optional<Wallet> existingWallet = walletRepository.findByUserId(event.getUserId());
        if (existingWallet.isEmpty()) {
            Wallet wallet = Wallet.builder()
                    .user(savedUser)
                    .availableBalance(BigDecimal.ZERO)
                    .blockedBalance(BigDecimal.ZERO)
                    .build();
            walletRepository.save(wallet);
            log.info("Created default empty wallet for user {}", event.getUserId());
        }
    }

    private void handleUserUpdated(UserUpdatedEvent event) {
        userRepository.findById(event.getUserId()).ifPresentOrElse(user -> {
            user.setEmail(event.getEmail());
            user.setUsername(event.getEmail());
            user.setFirstName(event.getFirstName());
            user.setLastName(event.getLastName());
            userRepository.save(user);
            log.info("Replicated User updated: {}", event.getUserId());
        }, () -> {
            // Safe fallback if update arrives before create
            User user = User.builder()
                    .id(event.getUserId())
                    .email(event.getEmail())
                    .username(event.getEmail())
                    .firstName(event.getFirstName())
                    .lastName(event.getLastName())
                    .build();
            User savedUser = userRepository.save(user);
            
            Wallet wallet = Wallet.builder()
                    .user(savedUser)
                    .availableBalance(BigDecimal.ZERO)
                    .blockedBalance(BigDecimal.ZERO)
                    .build();
            walletRepository.save(wallet);
        });
    }

    private void handleUserDeleted(UserDeletedEvent event) {
        walletRepository.findByUserId(event.getUserId()).ifPresent(walletRepository::delete);
        userRepository.findById(event.getUserId()).ifPresent(userRepository::delete);
        log.info("Replicated User deleted: {}", event.getUserId());
    }
}
