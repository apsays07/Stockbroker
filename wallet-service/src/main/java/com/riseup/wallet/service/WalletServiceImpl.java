package com.riseup.wallet.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.core.constants.enums.WalletTransactionType;
import com.riseup.wallet.exception.ResourceConflictException;
import com.riseup.wallet.exception.ResourceNotFoundException;
import com.riseup.backend.kafka.event.*;
import com.riseup.wallet.dto.WalletResponse;
import com.riseup.wallet.dto.WalletTransactionResponse;
import com.riseup.wallet.dto.WalletReservationResponse;
import com.riseup.wallet.entity.*;
import com.riseup.wallet.repository.*;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class WalletServiceImpl implements WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final WalletLedgerRepository walletLedgerRepository;
    private final WalletReservationRepository walletReservationRepository;
    private final OutboxRepository outboxRepository;
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;
    private final org.springframework.cache.CacheManager cacheManager;

    // Micrometer Counters
    private final Counter depositsCounter;
    private final Counter withdrawalsCounter;
    private final Counter reservationsCreatedCounter;
    private final Counter reservationsExpiredCounter;
    private final Counter reservationsConfirmedCounter;
    private final Counter idempotencyConflictsCounter;

    public WalletServiceImpl(
            UserRepository userRepository,
            WalletRepository walletRepository,
            WalletTransactionRepository walletTransactionRepository,
            WalletLedgerRepository walletLedgerRepository,
            WalletReservationRepository walletReservationRepository,
            OutboxRepository outboxRepository,
            AuditLogRepository auditLogRepository,
            ObjectMapper objectMapper,
            org.springframework.cache.CacheManager cacheManager,
            MeterRegistry meterRegistry) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.walletLedgerRepository = walletLedgerRepository;
        this.walletReservationRepository = walletReservationRepository;
        this.outboxRepository = outboxRepository;
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
        this.cacheManager = cacheManager;

        // Initialize Metrics
        this.depositsCounter = meterRegistry.counter("wallet_deposits_total");
        this.withdrawalsCounter = meterRegistry.counter("wallet_withdrawals_total");
        this.reservationsCreatedCounter = meterRegistry.counter("wallet_reservations_created_total");
        this.reservationsExpiredCounter = meterRegistry.counter("wallet_reservations_expired_total");
        this.reservationsConfirmedCounter = meterRegistry.counter("wallet_reservations_confirmed_total");
        this.idempotencyConflictsCounter = meterRegistry.counter("wallet_idempotency_conflicts_total");
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "wallet", key = "#userId")
    public WalletResponse getWallet(UUID userId) {
        Wallet wallet = getWalletEntityByUserId(userId);
        return new WalletResponse(wallet.getAvailableBalance(), wallet.getBlockedBalance());
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getBalance(UUID userId) {
        Wallet wallet = getWalletEntityByUserId(userId);
        return wallet.getAvailableBalance();
    }

    @Override
    @CacheEvict(value = {"wallet", "transactions"}, key = "#userId")
    public WalletResponse deposit(UUID userId, BigDecimal amount, String idempotencyKey) {
        amount = sanitizeAmount(amount);
        User user = getUserEntityById(userId);
        Wallet wallet = getWalletEntityByUserId(userId);

        // Idempotency check
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<WalletTransaction> existingTx = walletTransactionRepository.findByIdempotencyKey(idempotencyKey);
            if (existingTx.isPresent()) {
                WalletTransaction tx = existingTx.get();
                if (tx.getAmount().compareTo(amount) != 0 || !tx.getUser().getId().equals(userId)) {
                    idempotencyConflictsCounter.increment();
                    throw new ResourceConflictException("Idempotency conflict for key: " + idempotencyKey);
                }
                log.info("Duplicate deposit request detected for key: {}. Skipping.", idempotencyKey);
                return new WalletResponse(wallet.getAvailableBalance(), wallet.getBlockedBalance());
            }
        }

        // Apply deposit
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        String referenceId = UUID.randomUUID().toString();
        WalletTransaction transaction = WalletTransaction.builder()
                .user(user)
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.DEPOSIT)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(referenceId)
                .idempotencyKey(idempotencyKey)
                .remarks("Deposit of " + amount)
                .build();
        walletTransactionRepository.save(transaction);

        // Immutable Ledger Entry
        WalletLedger ledger = WalletLedger.builder()
                .wallet(savedWallet)
                .transactionReference(referenceId)
                .entryType("CREDIT")
                .amount(amount)
                .description("Deposit transaction reference: " + referenceId)
                .build();
        walletLedgerRepository.save(ledger);

        // Audit Log
        writeAuditLog(userId, "DEPOSIT", "WALLET", savedWallet.getId().toString(), "Funds credited: " + amount, "INFO");

        // Metrics
        depositsCounter.increment();

        // Kafka Event
        FundsCreditedEvent event = FundsCreditedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("wallet.funds.credited")
                .eventVersion("v1")
                .timestamp(Instant.now())
                .originService("wallet-service")
                .correlationId(idempotencyKey)
                .userId(userId)
                .transactionReference(referenceId)
                .amount(amount)
                .currency("INR")
                .remarks("Deposit credited successfully")
                .build();
        saveOutboxEvent(event, "Wallet", savedWallet.getId().toString());

        // Publish generic update event
        publishWalletUpdatedEvent(userId, savedWallet);

        return new WalletResponse(savedWallet.getAvailableBalance(), savedWallet.getBlockedBalance());
    }

    @Override
    @CacheEvict(value = {"wallet", "transactions"}, key = "#userId")
    public WalletResponse withdraw(UUID userId, BigDecimal amount, String idempotencyKey) {
        amount = sanitizeAmount(amount);
        User user = getUserEntityById(userId);
        Wallet wallet = getWalletEntityByUserId(userId);

        // Idempotency check
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<WalletTransaction> existingTx = walletTransactionRepository.findByIdempotencyKey(idempotencyKey);
            if (existingTx.isPresent()) {
                WalletTransaction tx = existingTx.get();
                if (tx.getAmount().compareTo(amount) != 0 || !tx.getUser().getId().equals(userId)) {
                    idempotencyConflictsCounter.increment();
                    throw new ResourceConflictException("Idempotency conflict for key: " + idempotencyKey);
                }
                log.info("Duplicate withdrawal request detected for key: {}. Skipping.", idempotencyKey);
                return new WalletResponse(wallet.getAvailableBalance(), wallet.getBlockedBalance());
            }
        }

        if (wallet.getAvailableBalance().compareTo(amount) < 0) {
            throw new ResourceConflictException("Insufficient wallet balance for withdrawal");
        }

        // Apply withdrawal
        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        String referenceId = UUID.randomUUID().toString();
        WalletTransaction transaction = WalletTransaction.builder()
                .user(user)
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.WITHDRAWAL)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(referenceId)
                .idempotencyKey(idempotencyKey)
                .remarks("Withdrawal of " + amount)
                .build();
        walletTransactionRepository.save(transaction);

        // Immutable Ledger Entry
        WalletLedger ledger = WalletLedger.builder()
                .wallet(savedWallet)
                .transactionReference(referenceId)
                .entryType("DEBIT")
                .amount(amount)
                .description("Withdrawal transaction reference: " + referenceId)
                .build();
        walletLedgerRepository.save(ledger);

        // Audit Log
        writeAuditLog(userId, "WITHDRAWAL", "WALLET", savedWallet.getId().toString(), "Funds debited: " + amount, "INFO");

        // Metrics
        withdrawalsCounter.increment();

        // Kafka Event
        FundsDebitedEvent event = FundsDebitedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("wallet.funds.debited")
                .eventVersion("v1")
                .timestamp(Instant.now())
                .originService("wallet-service")
                .correlationId(idempotencyKey)
                .userId(userId)
                .transactionReference(referenceId)
                .amount(amount)
                .currency("INR")
                .remarks("Withdrawal debited successfully")
                .build();
        saveOutboxEvent(event, "Wallet", savedWallet.getId().toString());

        // Publish generic update event
        publishWalletUpdatedEvent(userId, savedWallet);

        return new WalletResponse(savedWallet.getAvailableBalance(), savedWallet.getBlockedBalance());
    }

    @Override
    @CacheEvict(value = {"wallet", "transactions"}, key = "#userId")
    public void reserveFunds(UUID userId, BigDecimal amount, String orderReference, String idempotencyKey) {
        amount = sanitizeAmount(amount);
        Wallet wallet = getWalletEntityByUserId(userId);

        // Idempotency Check for Reservation
        Optional<WalletReservation> existingReservation = walletReservationRepository.findByOrderReference(orderReference);
        if (existingReservation.isPresent()) {
            WalletReservation res = existingReservation.get();
            if (res.getAmount().compareTo(amount) != 0 || !res.getWallet().getUser().getId().equals(userId)) {
                idempotencyConflictsCounter.increment();
                throw new ResourceConflictException("Reservation conflict for order: " + orderReference);
            }
            log.info("Duplicate reserve request detected for order: {}. Skipping.", orderReference);
            return;
        }

        if (wallet.getAvailableBalance().compareTo(amount) < 0) {
            throw new ResourceConflictException("Insufficient wallet balance for reservation");
        }

        // Apply Reservation
        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(amount));
        wallet.setBlockedBalance(wallet.getBlockedBalance().add(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        // Create reservation entry (PENDING -> RESERVED transition)
        WalletReservation reservation = WalletReservation.builder()
                .wallet(savedWallet)
                .orderReference(orderReference)
                .amount(amount)
                .status("RESERVED")
                .build();
        walletReservationRepository.save(reservation);

        String referenceId = UUID.randomUUID().toString();
        WalletTransaction transaction = WalletTransaction.builder()
                .user(savedWallet.getUser())
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.ORDER_BLOCK)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(referenceId)
                .idempotencyKey(idempotencyKey)
                .remarks("Reserved " + amount + " for order " + orderReference)
                .build();
        walletTransactionRepository.save(transaction);

        // Note: reserving keeps total balance constant, hence no credit/debit ledger entries are written yet.

        // Audit Log
        writeAuditLog(userId, "RESERVE_FUNDS", "RESERVATION", orderReference, "Reserved: " + amount, "INFO");

        // Metrics
        reservationsCreatedCounter.increment();

        // Kafka Event
        FundsReservedEvent event = FundsReservedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("wallet.funds.reserved")
                .eventVersion("v1")
                .timestamp(Instant.now())
                .originService("wallet-service")
                .correlationId(orderReference)
                .userId(userId)
                .transactionReference(referenceId)
                .orderReference(orderReference)
                .amount(amount)
                .currency("INR")
                .remarks("Funds blocked successfully")
                .build();
        saveOutboxEvent(event, "Wallet", savedWallet.getId().toString());

        publishWalletUpdatedEvent(userId, savedWallet);
    }

    @Override
    @CacheEvict(value = {"wallet", "transactions"}, key = "#userId")
    public void releaseFunds(UUID userId, BigDecimal amount, String orderReference, String idempotencyKey) {
        Wallet wallet = getWalletEntityByUserId(userId);

        WalletReservation reservation = walletReservationRepository.findByOrderReference(orderReference)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found for order reference: " + orderReference));

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            amount = reservation.getAmount();
        }

        // State Machine validation
        if (!"RESERVED".equals(reservation.getStatus())) {
            if ("RELEASED".equals(reservation.getStatus())) {
                log.info("Reservation {} already released. Skipping.", orderReference);
                return;
            }
            throw new ResourceConflictException("Invalid state transition from " + reservation.getStatus() + " to RELEASED");
        }

        // Apply Release
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(amount));
        wallet.setBlockedBalance(wallet.getBlockedBalance().subtract(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        reservation.setStatus("RELEASED");
        walletReservationRepository.save(reservation);

        String referenceId = UUID.randomUUID().toString();
        WalletTransaction transaction = WalletTransaction.builder()
                .user(savedWallet.getUser())
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.ORDER_RELEASE)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(referenceId)
                .idempotencyKey(idempotencyKey)
                .remarks("Released " + amount + " from order " + orderReference)
                .build();
        walletTransactionRepository.save(transaction);

        // Audit Log
        writeAuditLog(userId, "RELEASE_FUNDS", "RESERVATION", orderReference, "Released: " + amount, "INFO");

        // Kafka Event
        FundsReleasedEvent event = FundsReleasedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("wallet.funds.released")
                .eventVersion("v1")
                .timestamp(Instant.now())
                .originService("wallet-service")
                .correlationId(orderReference)
                .userId(userId)
                .transactionReference(referenceId)
                .orderReference(orderReference)
                .amount(amount)
                .currency("INR")
                .remarks("Funds released successfully")
                .build();
        saveOutboxEvent(event, "Wallet", savedWallet.getId().toString());

        publishWalletUpdatedEvent(userId, savedWallet);
    }

    @Override
    @Transactional
    public void expireReservation(String orderReference) {
        WalletReservation reservation = walletReservationRepository.findByOrderReference(orderReference)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found for order reference: " + orderReference));

        if (!"RESERVED".equals(reservation.getStatus())) {
            throw new ResourceConflictException("Cannot expire reservation in status: " + reservation.getStatus());
        }

        Wallet wallet = reservation.getWallet();
        BigDecimal amount = reservation.getAmount();
        UUID userId = wallet.getUser().getId();

        wallet.setAvailableBalance(wallet.getAvailableBalance().add(amount));
        wallet.setBlockedBalance(wallet.getBlockedBalance().subtract(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        reservation.setStatus("EXPIRED");
        walletReservationRepository.save(reservation);

        String referenceId = UUID.randomUUID().toString();
        WalletTransaction transaction = WalletTransaction.builder()
                .user(savedWallet.getUser())
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.ORDER_RELEASE)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(referenceId)
                .remarks("Expired reservation block for order " + orderReference)
                .build();
        walletTransactionRepository.save(transaction);

        // Audit Log
        writeAuditLog(userId, "EXPIRE_RESERVATION", "RESERVATION", orderReference, "Expired reservation of amount " + amount, "WARN");

        // Metrics
        reservationsExpiredCounter.increment();

        // Evict Caches programmatically
        evictWalletCaches(userId);

        // Kafka Event
        FundsReleasedEvent event = FundsReleasedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("wallet.funds.released")
                .eventVersion("v1")
                .timestamp(Instant.now())
                .originService("wallet-service")
                .correlationId(orderReference)
                .userId(userId)
                .transactionReference(referenceId)
                .orderReference(orderReference)
                .amount(amount)
                .currency("INR")
                .remarks("Reservation expired and automatically released")
                .build();
        saveOutboxEvent(event, "Wallet", savedWallet.getId().toString());

        publishWalletUpdatedEvent(userId, savedWallet);
    }

    private void evictWalletCaches(UUID userId) {
        try {
            org.springframework.cache.Cache walletCache = cacheManager.getCache("wallet");
            if (walletCache != null) {
                walletCache.evict(userId);
            }
            org.springframework.cache.Cache txCache = cacheManager.getCache("transactions");
            if (txCache != null) {
                txCache.evict(userId);
            }
        } catch (Exception e) {
            log.warn("Failed to evict wallet caches for user {}", userId, e);
        }
    }

    @Override
    @CacheEvict(value = {"wallet", "transactions"}, key = "#userId")
    public void commitReservedFunds(UUID userId, BigDecimal amount, String orderReference, String idempotencyKey) {
        amount = sanitizeAmount(amount);
        Wallet wallet = getWalletEntityByUserId(userId);

        WalletReservation reservation = walletReservationRepository.findByOrderReference(orderReference)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found for order reference: " + orderReference));

        // State Machine validation
        if (!"RESERVED".equals(reservation.getStatus())) {
            if ("CONFIRMED".equals(reservation.getStatus())) {
                log.info("Reservation {} already confirmed/committed. Skipping.", orderReference);
                return;
            }
            throw new ResourceConflictException("Invalid state transition from " + reservation.getStatus() + " to CONFIRMED");
        }

        // Apply Commit (settlement)
        wallet.setBlockedBalance(wallet.getBlockedBalance().subtract(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        reservation.setStatus("CONFIRMED");
        walletReservationRepository.save(reservation);

        String referenceId = UUID.randomUUID().toString();
        WalletTransaction transaction = WalletTransaction.builder()
                .user(savedWallet.getUser())
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.TRADE_EXECUTION)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(referenceId)
                .idempotencyKey(idempotencyKey)
                .remarks("Committed reserved " + amount + " for order " + orderReference)
                .build();
        walletTransactionRepository.save(transaction);

        // Immutable Ledger Entry (Debit - money leaves the wallet)
        WalletLedger ledger = WalletLedger.builder()
                .wallet(savedWallet)
                .transactionReference(referenceId)
                .entryType("DEBIT")
                .amount(amount)
                .description("Settled reserved funds for order: " + orderReference)
                .build();
        walletLedgerRepository.save(ledger);

        // Audit Log
        writeAuditLog(userId, "COMMIT_FUNDS", "RESERVATION", orderReference, "Committed: " + amount, "INFO");

        // Metrics
        reservationsConfirmedCounter.increment();

        // Kafka Event
        ReservationConfirmedEvent event = ReservationConfirmedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("wallet.reservation.confirmed")
                .eventVersion("v1")
                .timestamp(Instant.now())
                .originService("wallet-service")
                .correlationId(orderReference)
                .userId(userId)
                .transactionReference(referenceId)
                .orderReference(orderReference)
                .amount(amount)
                .currency("INR")
                .remarks("Funds settled successfully")
                .build();
        saveOutboxEvent(event, "Wallet", savedWallet.getId().toString());

        publishWalletUpdatedEvent(userId, savedWallet);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WalletTransactionResponse> getTransactions(UUID userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        Page<WalletTransaction> transactions = walletTransactionRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return transactions.map(tx -> new WalletTransactionResponse(
                tx.getTransactionType().name(),
                tx.getAmount(),
                tx.getReferenceId(),
                tx.getRemarks(),
                tx.getCreatedAt()
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WalletReservationResponse> getReservations(UUID userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        Page<WalletReservation> reservations = walletReservationRepository.findByWalletUserIdOrderByCreatedAtDesc(userId, pageable);
        return reservations.map(r -> new WalletReservationResponse(
                r.getOrderReference(),
                r.getAmount(),
                r.getStatus(),
                r.getCreatedAt()
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public void verifyLedgerConsistency(UUID userId) {
        Wallet wallet = getWalletEntityByUserId(userId);
        BigDecimal totalBalance = wallet.getAvailableBalance().add(wallet.getBlockedBalance());
        BigDecimal ledgerBalance = walletLedgerRepository.calculateLedgerBalanceByWalletId(wallet.getId());

        if (totalBalance.compareTo(ledgerBalance) != 0) {
            writeAuditLog(userId, "RECONCILIATION_DRIFT", "WALLET", wallet.getId().toString(),
                    "DRIFT DETECTED: total balance=" + totalBalance + ", ledger=" + ledgerBalance, "CRITICAL");
            throw new ResourceConflictException("Ledger inconsistency detected on wallet: " + wallet.getId());
        }
    }

    private User getUserEntityById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Wallet getWalletEntityByUserId(UUID userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
    }

    private BigDecimal sanitizeAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        return amount.setScale(4, RoundingMode.HALF_UP);
    }

    private void writeAuditLog(UUID userId, String action, String entityType, String entityId, String description, String severity) {
        AuditLog logEntry = AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .severity(severity)
                .createdAt(Instant.now())
                .build();
        auditLogRepository.save(logEntry);
    }

    private void saveOutboxEvent(BaseEvent event, String aggregateType, String aggregateId) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .id(event.getEventId())
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .eventType(event.getEventType())
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();
            outboxRepository.save(outboxEvent);
        } catch (Exception ex) {
            log.error("Failed to serialize and save outbox event", ex);
            throw new RuntimeException("Outbox serialization failure", ex);
        }
    }

    private void publishWalletUpdatedEvent(UUID userId, Wallet wallet) {
        WalletUpdatedEvent event = WalletUpdatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("wallet.updated")
                .eventVersion("v1")
                .timestamp(Instant.now())
                .originService("wallet-service")
                .userId(userId)
                .availableBalance(wallet.getAvailableBalance())
                .blockedBalance(wallet.getBlockedBalance())
                .build();
        saveOutboxEvent(event, "Wallet", wallet.getId().toString());
    }
}
