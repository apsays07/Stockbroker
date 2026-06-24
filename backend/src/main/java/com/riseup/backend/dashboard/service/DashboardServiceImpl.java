package com.riseup.backend.dashboard.service;

import com.riseup.backend.dashboard.dto.response.*;
import com.riseup.backend.portfolio.service.PortfolioService;
import com.riseup.backend.portfolio.dto.response.PortfolioSummaryResponse;
import com.riseup.backend.portfolio.domain.Holding;
import com.riseup.backend.portfolio.repository.HoldingRepository;
import com.riseup.backend.wallet.service.WalletService;
import com.riseup.backend.wallet.dto.response.WalletResponse;
import com.riseup.backend.trades.service.TradeService;
import com.riseup.backend.trades.dto.response.TradeSummaryResponse;
import com.riseup.backend.watchlist.service.WatchlistService;
import com.riseup.backend.orders.repository.OrderRepository;
import com.riseup.backend.core.constants.enums.OrderStatus;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final WalletService walletService;
    private final PortfolioService portfolioService;
    private final TradeService tradeService;
    private final WatchlistService watchlistService;
    private final HoldingRepository holdingRepository;
    private final OrderRepository orderRepository;

    public DashboardServiceImpl(
            WalletService walletService,
            PortfolioService portfolioService,
            TradeService tradeService,
            WatchlistService watchlistService,
            HoldingRepository holdingRepository,
            OrderRepository orderRepository) {
        this.walletService = walletService;
        this.portfolioService = portfolioService;
        this.tradeService = tradeService;
        this.watchlistService = watchlistService;
        this.holdingRepository = holdingRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Cacheable(value = "dashboard-summary", key = "#userId")
    public DashboardSummaryResponse getDashboardSummary(UUID userId) {
        WalletResponse wallet = walletService.getWallet(userId);
        PortfolioSummaryResponse portfolio = portfolioService.getSummary(userId);
        long tradeCount = tradeService.getTradeCount(userId);
        long watchlistCount = watchlistService.countWatchlist(userId);
        long orderCount = orderRepository.countByUser_Id(userId);
        long pendingOrderCount = orderRepository.countByUser_IdAndStatus(userId, OrderStatus.PENDING);

        return new DashboardSummaryResponse(
                wallet.availableBalance(),
                portfolio.totalCurrentValue(),
                portfolio.totalInvested(),
                portfolio.totalPnL(),
                portfolio.pnlPercentage(),
                portfolio.totalHoldings(),
                tradeCount,
                watchlistCount,
                orderCount,
                pendingOrderCount
        );
    }

    @Override
    public DashboardCountsResponse getDashboardCounts(UUID userId) {
        long holdingsCount = portfolioService.getHoldingCount(userId);
        long watchlistCount = watchlistService.countWatchlist(userId);
        long tradeCount = tradeService.getTradeCount(userId);
        long orderCount = orderRepository.countByUser_Id(userId);
        long pendingOrderCount = orderRepository.countByUser_IdAndStatus(userId, OrderStatus.PENDING);

        return new DashboardCountsResponse(holdingsCount, watchlistCount, tradeCount, orderCount, pendingOrderCount);
    }

    @Override
    public List<PortfolioPerformanceResponse> getPortfolioPerformance(UUID userId) {
        List<Holding> holdings = holdingRepository.findByUser_Id(userId);
        if (holdings.isEmpty()) {
            return Collections.emptyList();
        }
        return holdings.stream()
                .map(h -> {
                    BigDecimal currentValue = h.getStock().getCurrentPrice().multiply(BigDecimal.valueOf(h.getQuantity()));
                    BigDecimal pnl = currentValue.subtract(h.getInvestedValue());
                    BigDecimal pnlPct = calculatePnLPercentage(h);
                    return new PortfolioPerformanceResponse(
                            h.getStock().getSymbol(),
                            h.getStock().getCompanyName(),
                            h.getInvestedValue(),
                            currentValue,
                            pnl,
                            pnlPct
                    );
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<SectorAllocationResponse> getSectorAllocation(UUID userId) {
        List<Holding> holdings = holdingRepository.findByUser_Id(userId);
        if (holdings.isEmpty()) {
            return Collections.emptyList();
        }
        
        BigDecimal totalValue = BigDecimal.ZERO;
        Map<String, BigDecimal> sectorValues = new HashMap<>();

        for (Holding holding : holdings) {
            BigDecimal currentValue = holding.getStock().getCurrentPrice().multiply(BigDecimal.valueOf(holding.getQuantity()));
            String sector = holding.getStock().getSector();
            if (sector == null || sector.trim().isEmpty()) {
                sector = "Others";
            }
            sectorValues.put(sector, sectorValues.getOrDefault(sector, BigDecimal.ZERO).add(currentValue));
            totalValue = totalValue.add(currentValue);
        }

        List<SectorAllocationResponse> response = new ArrayList<>();
        if (totalValue.compareTo(BigDecimal.ZERO) > 0) {
            for (Map.Entry<String, BigDecimal> entry : sectorValues.entrySet()) {
                BigDecimal percentage = entry.getValue()
                        .divide(totalValue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                response.add(new SectorAllocationResponse(entry.getKey(), entry.getValue(), percentage));
            }
        }
        
        // Sort descending by sector value
        response.sort(Comparator.comparing(SectorAllocationResponse::value).reversed());
        return response;
    }

    @Override
    public List<TopPerformerResponse> getTopPerformers(UUID userId) {
        List<Holding> holdings = holdingRepository.findByUser_Id(userId);
        if (holdings.isEmpty()) {
            return Collections.emptyList();
        }
        return holdings.stream()
                .map(h -> new TopPerformerResponse(h.getStock().getSymbol(), calculatePnLPercentage(h)))
                .sorted((a, b) -> b.pnlPercentage().compareTo(a.pnlPercentage()))
                .limit(5)
                .collect(Collectors.toList());
    }

    @Override
    public List<TopPerformerResponse> getTopLosers(UUID userId) {
        List<Holding> holdings = holdingRepository.findByUser_Id(userId);
        if (holdings.isEmpty()) {
            return Collections.emptyList();
        }
        return holdings.stream()
                .map(h -> new TopPerformerResponse(h.getStock().getSymbol(), calculatePnLPercentage(h)))
                .sorted((a, b) -> a.pnlPercentage().compareTo(b.pnlPercentage()))
                .limit(5)
                .collect(Collectors.toList());
    }

    @Override
    public TradeAnalyticsResponse getTradeAnalytics(UUID userId) {
        TradeSummaryResponse tradeSummary = tradeService.getTradeSummary(userId);
        return new TradeAnalyticsResponse(
                tradeSummary.totalTrades(),
                tradeSummary.buyTrades(),
                tradeSummary.sellTrades(),
                tradeSummary.totalBuyValue(),
                tradeSummary.totalSellValue()
        );
    }

    private BigDecimal calculatePnLPercentage(Holding holding) {
        BigDecimal currentValue = holding.getStock().getCurrentPrice().multiply(BigDecimal.valueOf(holding.getQuantity()));
        BigDecimal investedValue = holding.getInvestedValue();
        BigDecimal unrealizedPnL = currentValue.subtract(investedValue);

        BigDecimal pnlPercentage = BigDecimal.ZERO;
        if (investedValue.compareTo(BigDecimal.ZERO) > 0) {
            pnlPercentage = unrealizedPnL.divide(investedValue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }
        return pnlPercentage;
    }
}
