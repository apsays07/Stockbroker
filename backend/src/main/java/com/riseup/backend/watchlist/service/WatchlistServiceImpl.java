package com.riseup.backend.watchlist.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.exception.ResourceConflictException;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.repository.StockRepository;
import com.riseup.backend.watchlist.domain.Watchlist;
import com.riseup.backend.watchlist.dto.request.AddWatchlistRequest;
import com.riseup.backend.watchlist.dto.response.WatchlistResponse;
import com.riseup.backend.watchlist.dto.response.WatchlistSummaryResponse;
import com.riseup.backend.watchlist.repository.WatchlistRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import com.riseup.backend.audit.annotation.Audit;
import com.riseup.backend.audit.domain.AuditActionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import com.riseup.backend.kafka.service.KafkaEventPublisher;
import com.riseup.backend.kafka.event.WatchlistUpdatedEvent;

@Service
@Transactional
public class WatchlistServiceImpl implements WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final StockRepository stockRepository;
    private final UserRepository userRepository;
    private final KafkaEventPublisher kafkaEventPublisher;

    public WatchlistServiceImpl(
            WatchlistRepository watchlistRepository,
            StockRepository stockRepository,
            UserRepository userRepository,
            KafkaEventPublisher kafkaEventPublisher) {
        this.watchlistRepository = watchlistRepository;
        this.stockRepository = stockRepository;
        this.userRepository = userRepository;
        this.kafkaEventPublisher = kafkaEventPublisher;
    }

    @Override
    @Audit(action = AuditActionType.WATCHLIST_ADD, entity = "WATCHLIST", description = "Add stock to watchlist")
    @CacheEvict(value = {"watchlist", "watchlist-summary"}, key = "#userId", allEntries = true)
    public WatchlistResponse addStock(UUID userId, AddWatchlistRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Stock stock = stockRepository.findBySymbol(request.symbol().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));

        if (watchlistRepository.existsByUserIdAndStockId(userId, stock.getId())) {
            throw new ResourceConflictException("Stock already exists in watchlist");
        }

        Watchlist watchlist = Watchlist.builder()
                .user(user)
                .stock(stock)
                .build();

        Watchlist saved = watchlistRepository.save(watchlist);

        kafkaEventPublisher.publish(WatchlistUpdatedEvent.builder()
                .userId(userId)
                .eventType("watchlist.updated")
                .symbol(stock.getSymbol())
                .action("ADD")
                .build());

        return new WatchlistResponse(
                stock.getSymbol(),
                stock.getCompanyName(),
                stock.getCurrentPrice(),
                stock.getDayHigh(),
                stock.getDayLow(),
                stock.getSector(),
                stock.getMarketStatus(),
                saved.getCreatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "watchlist", key = "#userId + ':' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public Page<WatchlistResponse> getWatchlist(UUID userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        return watchlistRepository.findByUserId(userId, pageable)
                .map(watchlist -> {
                    Stock stock = watchlist.getStock();
                    return new WatchlistResponse(
                            stock.getSymbol(),
                            stock.getCompanyName(),
                            stock.getCurrentPrice(),
                            stock.getDayHigh(),
                            stock.getDayLow(),
                            stock.getSector(),
                            stock.getMarketStatus(),
                            watchlist.getCreatedAt()
                    );
                });
    }

    @Override
    @Audit(action = AuditActionType.WATCHLIST_REMOVE, entity = "WATCHLIST", description = "Remove stock from watchlist")
    @CacheEvict(value = {"watchlist", "watchlist-summary"}, key = "#userId", allEntries = true)
    public void removeStock(UUID userId, String symbol) {
        Stock stock = stockRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));

        if (!watchlistRepository.existsByUserIdAndStockId(userId, stock.getId())) {
            throw new ResourceNotFoundException("Stock not found in watchlist");
        }

        watchlistRepository.deleteByUserIdAndStockId(userId, stock.getId());

        kafkaEventPublisher.publish(WatchlistUpdatedEvent.builder()
                .userId(userId)
                .eventType("watchlist.updated")
                .symbol(stock.getSymbol())
                .action("REMOVE")
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isInWatchlist(UUID userId, String symbol) {
        return stockRepository.findBySymbol(symbol.toUpperCase())
                .map(stock -> watchlistRepository.existsByUserIdAndStockId(userId, stock.getId()))
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public long countWatchlist(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        return watchlistRepository.countByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "watchlist-summary", key = "#userId")
    public WatchlistSummaryResponse getWatchlistSummary(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        List<Watchlist> watchlists = watchlistRepository.findByUserId(userId);
        if (watchlists.isEmpty()) {
            return new WatchlistSummaryResponse(0, "N/A", "N/A");
        }

        Watchlist topPerformer = null;
        BigDecimal maxChange = BigDecimal.valueOf(-999999);

        Watchlist worstPerformer = null;
        BigDecimal minChange = BigDecimal.valueOf(999999);

        for (Watchlist wl : watchlists) {
            Stock stock = wl.getStock();
            BigDecimal change = calculatePercentChange(stock);
            if (change.compareTo(maxChange) > 0) {
                maxChange = change;
                topPerformer = wl;
            }
            if (change.compareTo(minChange) < 0) {
                minChange = change;
                worstPerformer = wl;
            }
        }

        String topSymbol = topPerformer != null ? topPerformer.getStock().getSymbol() : "N/A";
        String worstSymbol = worstPerformer != null ? worstPerformer.getStock().getSymbol() : "N/A";

        return new WatchlistSummaryResponse(watchlists.size(), topSymbol, worstSymbol);
    }

    private BigDecimal calculatePercentChange(Stock stock) {
        BigDecimal current = stock.getCurrentPrice();
        BigDecimal prev = stock.getPreviousClose();
        if (prev == null || prev.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return current.subtract(prev)
                .divide(prev, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
}
