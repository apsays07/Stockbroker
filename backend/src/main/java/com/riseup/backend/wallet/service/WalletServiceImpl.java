package com.riseup.backend.wallet.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.constants.enums.WalletTransactionType;
import com.riseup.backend.core.exception.ResourceConflictException;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.wallet.domain.Wallet;
import com.riseup.backend.wallet.domain.WalletTransaction;
import com.riseup.backend.wallet.dto.request.DepositRequest;
import com.riseup.backend.wallet.dto.request.WithdrawRequest;
import com.riseup.backend.wallet.dto.response.WalletResponse;
import com.riseup.backend.wallet.dto.response.WalletTransactionResponse;
import com.riseup.backend.wallet.repository.WalletRepository;
import com.riseup.backend.wallet.repository.WalletTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.riseup.backend.notifications.service.NotificationService;
import com.riseup.backend.core.constants.enums.NotificationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.UUID;

@Service
@Transactional
public class WalletServiceImpl implements WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final NotificationService notificationService;
    private final Random random = new Random();

    public WalletServiceImpl(
            UserRepository userRepository,
            WalletRepository walletRepository,
            WalletTransactionRepository walletTransactionRepository,
            NotificationService notificationService) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWallet(UUID userId) {
        Wallet wallet = getWalletEntityByUserId(userId);
        return new WalletResponse(wallet.getAvailableBalance(), wallet.getBlockedBalance());
    }

    @Override
    @org.springframework.cache.annotation.CacheEvict(value = "dashboard-summary", key = "#userId")
    public WalletResponse deposit(UUID userId, DepositRequest request) {
        User user = getUserEntityById(userId);
        Wallet wallet = getWalletEntityByUserId(userId);

        BigDecimal amount = request.amount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero");
        }

        wallet.setAvailableBalance(wallet.getAvailableBalance().add(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        String referenceId = generateReferenceId("DEP");
        WalletTransaction transaction = WalletTransaction.builder()
                .user(user)
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.DEPOSIT)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(referenceId)
                .remarks("Deposit of " + amount)
                .build();
        walletTransactionRepository.save(transaction);

        notificationService.createNotification(
                userId,
                "Wallet Credited",
                "Deposited ₹" + amount,
                NotificationType.WALLET_DEPOSIT
        );

        return new WalletResponse(savedWallet.getAvailableBalance(), savedWallet.getBlockedBalance());
    }

    @Override
    @org.springframework.cache.annotation.CacheEvict(value = "dashboard-summary", key = "#userId")
    public WalletResponse withdraw(UUID userId, WithdrawRequest request) {
        User user = getUserEntityById(userId);
        Wallet wallet = getWalletEntityByUserId(userId);

        BigDecimal amount = request.amount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero");
        }

        if (wallet.getAvailableBalance().compareTo(amount) < 0) {
            throw new ResourceConflictException("Insufficient wallet balance");
        }

        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        String referenceId = generateReferenceId("WDL");
        WalletTransaction transaction = WalletTransaction.builder()
                .user(user)
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.WITHDRAWAL)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(referenceId)
                .remarks("Withdrawal of " + amount)
                .build();
        walletTransactionRepository.save(transaction);

        notificationService.createNotification(
                userId,
                "Wallet Debited",
                "Withdrew ₹" + amount,
                NotificationType.WALLET_WITHDRAWAL
        );

        return new WalletResponse(savedWallet.getAvailableBalance(), savedWallet.getBlockedBalance());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WalletTransactionResponse> getTransactions(UUID userId, Pageable pageable) {
        // Validate user existence first
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        Page<WalletTransaction> transactions = walletTransactionRepository.findByUser_Id(userId, pageable);
        return transactions.map(tx -> new WalletTransactionResponse(
                tx.getTransactionType().name(),
                tx.getAmount(),
                tx.getReferenceId(),
                tx.getRemarks(),
                tx.getCreatedAt()
        ));
    }

    @Override
    @org.springframework.cache.annotation.CacheEvict(value = "dashboard-summary", key = "#userId")
    public void reserveFunds(UUID userId, BigDecimal amount, String orderReference) {
        User user = getUserEntityById(userId);
        Wallet wallet = getWalletEntityByUserId(userId);

        if (wallet.getAvailableBalance().compareTo(amount) < 0) {
            throw new ResourceConflictException("Insufficient wallet balance for reservation");
        }

        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(amount));
        wallet.setBlockedBalance(wallet.getBlockedBalance().add(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        WalletTransaction transaction = WalletTransaction.builder()
                .user(user)
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.ORDER_BLOCK)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(orderReference)
                .remarks("Reserved ₹" + amount + " for order " + orderReference)
                .build();
        walletTransactionRepository.save(transaction);
    }

    @Override
    @org.springframework.cache.annotation.CacheEvict(value = "dashboard-summary", key = "#userId")
    public void releaseFunds(UUID userId, BigDecimal amount, String orderReference) {
        User user = getUserEntityById(userId);
        Wallet wallet = getWalletEntityByUserId(userId);

        if (wallet.getBlockedBalance().compareTo(amount) < 0) {
            throw new ResourceConflictException("Insufficient blocked balance for release");
        }

        wallet.setAvailableBalance(wallet.getAvailableBalance().add(amount));
        wallet.setBlockedBalance(wallet.getBlockedBalance().subtract(amount));
        Wallet savedWallet = walletRepository.save(wallet);

        WalletTransaction transaction = WalletTransaction.builder()
                .user(user)
                .wallet(savedWallet)
                .transactionType(WalletTransactionType.ORDER_RELEASE)
                .amount(amount)
                .balanceAfterTransaction(savedWallet.getAvailableBalance())
                .referenceId(orderReference)
                .remarks("Released ₹" + amount + " from order " + orderReference)
                .build();
        walletTransactionRepository.save(transaction);
    }

    private User getUserEntityById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Wallet getWalletEntityByUserId(UUID userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
    }

    private String generateReferenceId(String prefix) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomNum = 10000 + random.nextInt(90000); // Ensures 5-digit number
        return String.format("%s-%s-%d", prefix, dateStr, randomNum);
    }
}
