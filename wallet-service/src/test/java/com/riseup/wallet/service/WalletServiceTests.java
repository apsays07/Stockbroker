package com.riseup.wallet.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.core.constants.enums.WalletTransactionType;
import com.riseup.wallet.exception.ResourceConflictException;
import com.riseup.wallet.exception.ResourceNotFoundException;
import com.riseup.wallet.dto.WalletResponse;
import com.riseup.wallet.entity.User;
import com.riseup.wallet.entity.Wallet;
import com.riseup.wallet.entity.WalletReservation;
import com.riseup.wallet.repository.*;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTests {

    @Mock
    private UserRepository userRepository;
    @Mock
    private WalletRepository walletRepository;
    @Mock
    private WalletTransactionRepository walletTransactionRepository;
    @Mock
    private WalletLedgerRepository walletLedgerRepository;
    @Mock
    private WalletReservationRepository walletReservationRepository;
    @Mock
    private OutboxRepository outboxRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private CacheManager cacheManager;
    @Mock
    private Cache cache;
    @Mock
    private MeterRegistry meterRegistry;
    @Mock
    private Counter counter;

    private WalletServiceImpl walletService;
    private UUID userId;
    private User user;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = User.builder()
                .id(userId)
                .email("test@riseup.com")
                .username("testuser")
                .build();

        wallet = Wallet.builder()
                .id(1L)
                .user(user)
                .availableBalance(new BigDecimal("1000.0000"))
                .blockedBalance(BigDecimal.ZERO)
                .build();

        // Stub MeterRegistry calls
        when(meterRegistry.counter(anyString())).thenReturn(counter);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        walletService = new WalletServiceImpl(
                userRepository,
                walletRepository,
                walletTransactionRepository,
                walletLedgerRepository,
                walletReservationRepository,
                outboxRepository,
                auditLogRepository,
                objectMapper,
                cacheManager,
                meterRegistry
        );
    }

    @Test
    void testDeposit_Success() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(walletRepository.findByUserId(userId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        WalletResponse response = walletService.deposit(userId, new BigDecimal("500.0000"), "idemp-dep-123");

        assertNotNull(response);
        assertEquals(new BigDecimal("1500.0000"), response.availableBalance());
        verify(walletLedgerRepository, times(1)).save(any());
        verify(walletTransactionRepository, times(1)).save(any());
        verify(outboxRepository, times(2)).save(any()); // Credits + update outbox event
    }

    @Test
    void testWithdraw_Success() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(walletRepository.findByUserId(userId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        WalletResponse response = walletService.withdraw(userId, new BigDecimal("300.0000"), "idemp-wth-123");

        assertNotNull(response);
        assertEquals(new BigDecimal("700.0000"), response.availableBalance());
        verify(walletLedgerRepository, times(1)).save(any());
        verify(walletTransactionRepository, times(1)).save(any());
    }

    @Test
    void testWithdraw_InsufficientBalance() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(walletRepository.findByUserId(userId)).thenReturn(Optional.of(wallet));

        assertThrows(ResourceConflictException.class, () -> 
                walletService.withdraw(userId, new BigDecimal("2000.0000"), "idemp-wth-456")
        );
    }

    @Test
    void testReserveFunds_Success() {
        when(walletRepository.findByUserId(userId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        walletService.reserveFunds(userId, new BigDecimal("200.0000"), "ORDER-999", "idemp-res-123");

        assertEquals(new BigDecimal("800.0000"), wallet.getAvailableBalance());
        assertEquals(new BigDecimal("200.0000"), wallet.getBlockedBalance());
        verify(walletReservationRepository, times(1)).save(any());
    }

    @Test
    void testVerifyLedgerConsistency_DriftDetected() {
        when(walletRepository.findByUserId(userId)).thenReturn(Optional.of(wallet));
        // Ledger balance sums up to 1000, but wallet balance is 1000 + 0 = 1000. Let's return 900 on ledger calculation:
        when(walletLedgerRepository.calculateLedgerBalanceByWalletId(1L)).thenReturn(new BigDecimal("900.0000"));

        assertThrows(ResourceConflictException.class, () -> 
                walletService.verifyLedgerConsistency(userId)
        );
        verify(auditLogRepository, times(1)).save(any());
    }
}
