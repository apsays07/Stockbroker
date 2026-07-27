package com.riseup.backend.admin.service.impl;

import com.riseup.backend.admin.dto.AdminTradingAnalyticsResponse;
import com.riseup.backend.admin.dto.AdminUserAnalyticsResponse;
import com.riseup.backend.admin.service.AdminAnalyticsService;
import com.riseup.backend.auth.domain.UserStatus;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.constants.enums.TradeType;
import com.riseup.backend.trades.repository.TradeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Service
@Transactional(readOnly = true)
public class AdminAnalyticsServiceImpl implements AdminAnalyticsService {

    private final UserRepository userRepository;
    private final TradeRepository tradeRepository;

    public AdminAnalyticsServiceImpl(UserRepository userRepository, TradeRepository tradeRepository) {
        this.userRepository = userRepository;
        this.tradeRepository = tradeRepository;
    }

    @Override
    public AdminTradingAnalyticsResponse getTradingStatistics() {
        long totalTrades = tradeRepository.count();
        long buyTrades = tradeRepository.countByTradeType(TradeType.BUY);
        long sellTrades = tradeRepository.countByTradeType(TradeType.SELL);
        BigDecimal tradeVolume = tradeRepository.sumTotalAmount();
        long activeTraders = tradeRepository.countDistinctTraders();

        return new AdminTradingAnalyticsResponse(
                totalTrades,
                buyTrades,
                sellTrades,
                tradeVolume,
                activeTraders
        );
    }

    @Override
    public AdminUserAnalyticsResponse getUserStatistics() {
        Instant startOfDay = Instant.now().truncatedTo(ChronoUnit.DAYS);
        Instant startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        long registrationsToday = userRepository.countByCreatedAtAfter(startOfDay);
        long registrationsThisMonth = userRepository.countByCreatedAtAfter(startOfMonth);
        long activeUsers = userRepository.countByStatusAndDeletedFalse(UserStatus.ACTIVE);
        long suspendedUsers = userRepository.countByStatusAndDeletedFalse(UserStatus.SUSPENDED);

        return new AdminUserAnalyticsResponse(
                registrationsToday,
                registrationsThisMonth,
                activeUsers,
                suspendedUsers
        );
    }
}
