package com.riseup.backend.trades.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.constants.enums.MarketStatus;
import com.riseup.backend.core.constants.enums.TradeStatus;
import com.riseup.backend.core.constants.enums.TradeType;
import com.riseup.backend.core.constants.enums.WalletTransactionType;
import com.riseup.backend.core.exception.ResourceConflictException;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.repository.StockRepository;
import com.riseup.backend.portfolio.domain.Holding;
import com.riseup.backend.portfolio.repository.HoldingRepository;
import com.riseup.backend.portfolio.service.PortfolioService;
import com.riseup.backend.trades.domain.Trade;
import com.riseup.backend.trades.dto.request.BuyStockRequest;
import com.riseup.backend.trades.dto.request.SellStockRequest;
import com.riseup.backend.trades.dto.response.*;
import com.riseup.backend.trades.repository.TradeRepository;
import com.riseup.backend.wallet.domain.Wallet;
import com.riseup.backend.wallet.domain.WalletTransaction;
import com.riseup.backend.wallet.repository.WalletRepository;
import com.riseup.backend.wallet.repository.WalletTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.riseup.backend.notifications.service.NotificationService;
import com.riseup.backend.core.constants.enums.NotificationType;

import com.riseup.backend.wallet.service.WalletService;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
@Transactional
@Slf4j
public class TradeServiceImpl implements TradeService {

    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final HoldingRepository holdingRepository;
    private final TradeRepository tradeRepository;
    private final PortfolioService portfolioService;
    private final NotificationService notificationService;
    private final WalletService walletService;
    private final Random random = new Random();

    public TradeServiceImpl(
            UserRepository userRepository,
            StockRepository stockRepository,
            WalletRepository walletRepository,
            WalletTransactionRepository walletTransactionRepository,
            HoldingRepository holdingRepository,
            TradeRepository tradeRepository,
            PortfolioService portfolioService,
            NotificationService notificationService,
            WalletService walletService) {
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.holdingRepository = holdingRepository;
        this.tradeRepository = tradeRepository;
        this.portfolioService = portfolioService;
        this.notificationService = notificationService;
        this.walletService = walletService;
    }

    @Override
    @org.springframework.cache.annotation.CacheEvict(value = "dashboard-summary", key = "#userId")
    public TradeResponse buyStock(UUID userId, BuyStockRequest request) {
        String symbol = request.symbol();
        int quantity = request.quantity();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));

        // Check active status
        if (!stock.getIsActive()) {
            throw new ResourceConflictException("Stock is currently unavailable for trading");
        }

        // Check market status
        if (stock.getMarketStatus() != MarketStatus.OPEN) {
            throw new ResourceConflictException("Market is currently closed");
        }

        BigDecimal currentPrice = stock.getCurrentPrice();
        BigDecimal totalAmount = currentPrice.multiply(BigDecimal.valueOf(quantity));

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        if (wallet.getAvailableBalance().compareTo(totalAmount) < 0) {
            throw new ResourceConflictException("Insufficient wallet balance");
        }

        // Deduct wallet balance
        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(totalAmount));
        walletRepository.save(wallet);

        // Save wallet transaction
        String remarks = "Bought " + quantity + " shares of " + symbol;
        WalletTransaction transaction = WalletTransaction.builder()
                .user(user)
                .wallet(wallet)
                .transactionType(WalletTransactionType.TRADE_EXECUTION)
                .amount(totalAmount)
                .balanceAfterTransaction(wallet.getAvailableBalance())
                .referenceId(generateReferenceId("TXN"))
                .remarks(remarks)
                .build();
        walletTransactionRepository.save(transaction);

        // Update portfolio holding
        portfolioService.addHolding(userId, symbol, quantity, currentPrice);

        // Save trade record
        String tradeRef = generateTradeReference();
        Trade trade = Trade.builder()
                .tradeReference(tradeRef)
                .user(user)
                .stock(stock)
                .tradeType(TradeType.BUY)
                .quantity(quantity)
                .price(currentPrice)
                .totalAmount(totalAmount)
                .status(TradeStatus.COMPLETED)
                .build();
        Trade savedTrade = tradeRepository.save(trade);

        notificationService.createNotification(
                userId,
                "Trade Executed",
                "Bought " + quantity + " shares of " + symbol,
                NotificationType.TRADE_EXECUTED
        );

        return new TradeResponse(
                savedTrade.getId(),
                savedTrade.getTradeReference(),
                symbol,
                TradeType.BUY,
                quantity,
                currentPrice,
                totalAmount,
                TradeStatus.COMPLETED,
                savedTrade.getCreatedAt()
        );
    }

    @Override
    @org.springframework.cache.annotation.CacheEvict(value = "dashboard-summary", key = "#userId")
    public TradeResponse sellStock(UUID userId, SellStockRequest request) {
        String symbol = request.symbol();
        int quantity = request.quantity();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));

        // Check active status
        if (!stock.getIsActive()) {
            throw new ResourceConflictException("Stock is currently unavailable for trading");
        }

        // Check market status
        if (stock.getMarketStatus() != MarketStatus.OPEN) {
            throw new ResourceConflictException("Market is currently closed");
        }

        // Validate holding exists and has sufficient quantity
        Holding holding = holdingRepository.findByUser_IdAndStock_Id(userId, stock.getId())
                .orElseThrow(() -> new ResourceConflictException("Insufficient holding quantity"));

        if (holding.getQuantity() < quantity) {
            throw new ResourceConflictException("Insufficient holding quantity");
        }

        BigDecimal currentPrice = stock.getCurrentPrice();
        BigDecimal totalAmount = currentPrice.multiply(BigDecimal.valueOf(quantity));

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        // Credit wallet balance
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(totalAmount));
        walletRepository.save(wallet);

        // Save wallet transaction
        String remarks = "Sold " + quantity + " shares of " + symbol;
        WalletTransaction transaction = WalletTransaction.builder()
                .user(user)
                .wallet(wallet)
                .transactionType(WalletTransactionType.TRADE_EXECUTION)
                .amount(totalAmount)
                .balanceAfterTransaction(wallet.getAvailableBalance())
                .referenceId(generateReferenceId("TXN"))
                .remarks(remarks)
                .build();
        walletTransactionRepository.save(transaction);

        // Update portfolio holding
        portfolioService.removeHolding(userId, symbol, quantity);

        // Save trade record
        String tradeRef = generateTradeReference();
        Trade trade = Trade.builder()
                .tradeReference(tradeRef)
                .user(user)
                .stock(stock)
                .tradeType(TradeType.SELL)
                .quantity(quantity)
                .price(currentPrice)
                .totalAmount(totalAmount)
                .status(TradeStatus.COMPLETED)
                .build();
        Trade savedTrade = tradeRepository.save(trade);

        notificationService.createNotification(
                userId,
                "Trade Executed",
                "Sold " + quantity + " shares of " + symbol,
                NotificationType.TRADE_EXECUTED
        );

        return new TradeResponse(
                savedTrade.getId(),
                savedTrade.getTradeReference(),
                symbol,
                TradeType.SELL,
                quantity,
                currentPrice,
                totalAmount,
                TradeStatus.COMPLETED,
                savedTrade.getCreatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TradeHistoryResponse> getTradeHistory(UUID userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        Page<Trade> trades = tradeRepository.findByUser_IdOrderByCreatedAtDesc(userId, pageable);
        return trades.map(t -> new TradeHistoryResponse(
                t.getId(),
                t.getTradeReference(),
                t.getStock().getSymbol(),
                t.getTradeType(),
                t.getQuantity(),
                t.getPrice(),
                t.getTotalAmount(),
                t.getStatus(),
                t.getCreatedAt()
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public TradeSummaryResponse getTradeSummary(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        List<Trade> trades = tradeRepository.findByUser_Id(userId);
        long totalTrades = trades.size();
        long buyTrades = 0;
        long sellTrades = 0;
        BigDecimal totalBuyValue = BigDecimal.ZERO;
        BigDecimal totalSellValue = BigDecimal.ZERO;

        for (Trade t : trades) {
            if (t.getTradeType() == TradeType.BUY) {
                buyTrades++;
                totalBuyValue = totalBuyValue.add(t.getTotalAmount());
            } else if (t.getTradeType() == TradeType.SELL) {
                sellTrades++;
                totalSellValue = totalSellValue.add(t.getTotalAmount());
            }
        }

        return new TradeSummaryResponse(totalTrades, buyTrades, sellTrades, totalBuyValue, totalSellValue);
    }

    @Override
    @Transactional(readOnly = true)
    public long getTradeCount(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        return tradeRepository.countByUser_Id(userId);
    }

    private String generateTradeReference() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomNum = 10000 + random.nextInt(90000); // Ensures 5-digit number
        return String.format("TRD-%s-%d", dateStr, randomNum);
    }

    private String generateReferenceId(String prefix) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomNum = 10000 + random.nextInt(90000); // Ensures 5-digit number
        return String.format("%s-%s-%d", prefix, dateStr, randomNum);
    }

    @Override
    @org.springframework.cache.annotation.CacheEvict(value = "dashboard-summary", key = "#userId")
    public TradeResponse executeTradeForOrder(UUID userId, Long orderId, String orderReference, String symbol, int quantity, TradeType tradeType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));

        BigDecimal currentPrice = stock.getCurrentPrice();
        BigDecimal totalAmount = currentPrice.multiply(BigDecimal.valueOf(quantity));

        if (tradeType == TradeType.BUY) {
            walletService.commitReservedFunds(userId, totalAmount, orderReference);
            portfolioService.addHolding(userId, symbol, quantity, currentPrice);
        } else {
            portfolioService.removeHolding(userId, symbol, quantity);
            walletService.deposit(userId, new com.riseup.backend.wallet.dto.request.DepositRequest(totalAmount));
        }

        String tradeRef = generateTradeReference();
        Trade trade = Trade.builder()
                .tradeReference(tradeRef)
                .user(user)
                .stock(stock)
                .tradeType(tradeType)
                .quantity(quantity)
                .price(currentPrice)
                .totalAmount(totalAmount)
                .status(TradeStatus.COMPLETED)
                .orderId(orderId)
                .orderReference(orderReference)
                .build();
        Trade savedTrade = tradeRepository.save(trade);

        notificationService.createNotification(
                userId,
                "Trade Executed",
                (tradeType == TradeType.BUY ? "Bought " : "Sold ") + quantity + " shares of " + symbol,
                NotificationType.TRADE_EXECUTED
        );

        return new TradeResponse(
                savedTrade.getId(),
                savedTrade.getTradeReference(),
                symbol,
                tradeType,
                quantity,
                currentPrice,
                totalAmount,
                TradeStatus.COMPLETED,
                savedTrade.getCreatedAt()
        );
    }

    @Override
    @org.springframework.cache.annotation.CacheEvict(value = "dashboard-summary", key = "#userId")
    public void cancelTradeForOrder(UUID userId, Long orderId) {
        Trade trade = tradeRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found for order ID: " + orderId));

        if (trade.getStatus() == TradeStatus.FAILED) {
            log.info("Trade for order ID: {} is already cancelled/failed", orderId);
            return;
        }

        trade.setStatus(TradeStatus.FAILED);
        tradeRepository.save(trade);

        if (trade.getTradeType() == TradeType.BUY) {
            walletService.deposit(userId, new com.riseup.backend.wallet.dto.request.DepositRequest(trade.getTotalAmount()));
        } else {
            portfolioService.addHolding(userId, trade.getStock().getSymbol(), trade.getQuantity(), trade.getPrice());
        }

        notificationService.createNotification(
                userId,
                "Trade Cancelled",
                "Cancelled trade of " + trade.getQuantity() + " shares of " + trade.getStock().getSymbol(),
                NotificationType.SYSTEM
        );
    }
}
