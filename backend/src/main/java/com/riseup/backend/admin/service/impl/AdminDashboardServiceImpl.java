package com.riseup.backend.admin.service.impl;

import com.riseup.backend.admin.dto.AdminDashboardResponse;
import com.riseup.backend.admin.service.AdminDashboardService;
import com.riseup.backend.auth.domain.UserStatus;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.constants.enums.OrderStatus;
import com.riseup.backend.notifications.repository.NotificationRepository;
import com.riseup.backend.notifications.repository.PriceAlertRepository;
import com.riseup.backend.orders.repository.OrderRepository;
import com.riseup.backend.trades.repository.TradeRepository;
import com.riseup.backend.wallet.repository.WalletRepository;
import com.riseup.backend.wallet.repository.WalletTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Transactional(readOnly = true)
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final PriceAlertRepository priceAlertRepository;
    private final NotificationRepository notificationRepository;

    public AdminDashboardServiceImpl(
            UserRepository userRepository,
            OrderRepository orderRepository,
            TradeRepository tradeRepository,
            WalletRepository walletRepository,
            WalletTransactionRepository walletTransactionRepository,
            PriceAlertRepository priceAlertRepository,
            NotificationRepository notificationRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.tradeRepository = tradeRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.priceAlertRepository = priceAlertRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    public AdminDashboardResponse getDashboardSummary() {
        Instant startOfDay = Instant.now().truncatedTo(ChronoUnit.DAYS);
        Instant now = Instant.now();

        long totalUsers = userRepository.countByDeletedFalse();
        long activeUsers = userRepository.countByStatusAndDeletedFalse(UserStatus.ACTIVE);
        long suspendedUsers = userRepository.countByStatusAndDeletedFalse(UserStatus.SUSPENDED);
        long blockedUsers = userRepository.countByStatusAndDeletedFalse(UserStatus.BLOCKED);

        long totalOrders = orderRepository.count();
        long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);
        long executedOrders = orderRepository.countByStatus(OrderStatus.FILLED);

        long todayTrades = tradeRepository.countByCreatedAtAfter(startOfDay);
        BigDecimal todayVolume = tradeRepository.sumTotalAmountAfter(startOfDay);
        BigDecimal totalWalletBalance = walletRepository.sumTotalBalance();

        long todayRegistrations = userRepository.countByCreatedAtAfter(startOfDay);
        BigDecimal todayDeposits = walletTransactionRepository.sumDepositsAfter(startOfDay);
        BigDecimal todayWithdrawals = walletTransactionRepository.sumWithdrawalsAfter(startOfDay);
        long todayOrders = orderRepository.countByCreatedAtAfter(startOfDay);

        long activeSessions = 0L;
        long totalAlerts = priceAlertRepository.count();
        long totalNotifications = notificationRepository.count();
        long executedOrdersToday = orderRepository.countByStatusAndCreatedAtAfter(OrderStatus.FILLED, startOfDay);

        return new AdminDashboardResponse(
                totalUsers,
                activeUsers,
                suspendedUsers,
                blockedUsers,
                totalOrders,
                pendingOrders,
                executedOrders,
                todayTrades,
                todayVolume,
                totalWalletBalance,
                todayRegistrations,
                todayDeposits,
                todayWithdrawals,
                todayOrders,
                activeSessions,
                totalAlerts,
                totalNotifications,
                executedOrdersToday
        );
    }
}
