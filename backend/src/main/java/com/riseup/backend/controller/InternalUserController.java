package com.riseup.backend.controller;

import com.riseup.backend.admin.dto.*;
import com.riseup.backend.orders.repository.OrderRepository;
import com.riseup.backend.portfolio.domain.Holding;
import com.riseup.backend.portfolio.repository.HoldingRepository;
import com.riseup.backend.wallet.domain.Wallet;
import com.riseup.backend.wallet.repository.WalletRepository;
import com.riseup.backend.wallet.repository.WalletTransactionRepository;
import com.riseup.backend.notifications.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/internal/users")
@RequiredArgsConstructor
public class InternalUserController {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final HoldingRepository holdingRepository;
    private final OrderRepository orderRepository;
    private final NotificationRepository notificationRepository;

    @GetMapping("/{userId}/wallet")
    public AdminWalletResponse getUserWallet(@PathVariable UUID userId) {
        Wallet wallet = walletRepository.findByUserId(userId).orElse(null);
        if (wallet == null) {
            return null;
        }
        BigDecimal totalDeposits = walletTransactionRepository.sumDepositsByWalletId(wallet.getId());
        BigDecimal totalWithdrawals = walletTransactionRepository.sumWithdrawalsByWalletId(wallet.getId());
        return new AdminWalletResponse(
                userId,
                wallet.getUser().getEmail(),
                wallet.getAvailableBalance().add(wallet.getBlockedBalance()),
                totalDeposits,
                totalWithdrawals
        );
    }

    @GetMapping("/{userId}/portfolio")
    public AdminPortfolioResponse getUserPortfolio(@PathVariable UUID userId) {
        List<Holding> holdings = holdingRepository.findByUser_Id(userId);
        BigDecimal investedAmount = BigDecimal.ZERO;
        BigDecimal currentValue = BigDecimal.ZERO;
        String email = "unknown@riseup.com";
        for (Holding h : holdings) {
            investedAmount = investedAmount.add(h.getInvestedValue());
            BigDecimal currentStockPrice = h.getStock().getCurrentPrice();
            currentValue = currentValue.add(BigDecimal.valueOf(h.getQuantity()).multiply(currentStockPrice));
            email = h.getUser().getEmail();
        }
        BigDecimal profitLoss = currentValue.subtract(investedAmount);
        return new AdminPortfolioResponse(
                userId,
                email,
                investedAmount,
                currentValue,
                profitLoss
        );
    }

    @GetMapping("/{userId}/orders")
    public List<AdminOrderResponse> getUserOrders(@PathVariable UUID userId) {
        return orderRepository
                .findByUser_IdOrderByCreatedAtDesc(userId, PageRequest.of(0, 10))
                .getContent().stream()
                .map(o -> new AdminOrderResponse(
                        o.getId(),
                        o.getOrderReference(),
                        o.getUser().getId(),
                        o.getUser().getEmail(),
                        o.getStock().getSymbol(),
                        o.getOrderType().name(),
                        o.getTransactionType().name(),
                        o.getQuantity(),
                        o.getFilledQuantity(),
                        o.getLimitPrice(),
                        o.getExecutionPrice(),
                        o.getTotalAmount(),
                        o.getStatus().name(),
                        o.getCreatedAt(),
                        o.getUpdatedAt()
                ))
                .collect(Collectors.toList());
    }

    @GetMapping("/{userId}/activity")
    public AdminUserActivityResponse getUserActivity(@PathVariable UUID userId) {
        List<AdminOrderResponse> orders = getUserOrders(userId);

        List<AdminUserActivityResponse.AdminWalletTransactionResponse> txs = walletTransactionRepository
                .findByUser_IdOrderByCreatedAtDesc(userId).stream()
                .limit(10)
                .map(t -> new AdminUserActivityResponse.AdminWalletTransactionResponse(
                        t.getId(),
                        t.getTransactionType().name(),
                        t.getAmount(),
                        t.getBalanceAfterTransaction(),
                        t.getReferenceId(),
                        t.getRemarks(),
                        t.getCreatedAt()
                )).collect(Collectors.toList());

        List<AdminUserActivityResponse.AdminNotificationResponse> notifications = notificationRepository
                .findByUser_IdOrderByCreatedAtDesc(userId, PageRequest.of(0, 10))
                .getContent().stream()
                .map(n -> new AdminUserActivityResponse.AdminNotificationResponse(
                        n.getId(),
                        n.getNotificationType().name(),
                        n.getTitle(),
                        n.getMessage(),
                        n.getIsRead(),
                        n.getCreatedAt()
                )).collect(Collectors.toList());

        return new AdminUserActivityResponse(orders, txs, notifications);
    }
}
