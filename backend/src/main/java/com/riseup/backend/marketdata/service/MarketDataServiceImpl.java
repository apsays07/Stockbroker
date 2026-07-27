package com.riseup.backend.marketdata.service;

import com.riseup.backend.core.constants.enums.MarketStatus;
import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.dto.response.*;
import com.riseup.backend.marketdata.mapper.StockMapper;
import com.riseup.backend.marketdata.repository.StockPriceHistoryRepository;
import com.riseup.backend.marketdata.repository.StockRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.micrometer.observation.annotation.Observed;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MarketDataServiceImpl implements MarketDataService {

    private final StockRepository stockRepository;
    private final StockPriceHistoryRepository stockPriceHistoryRepository;

    public MarketDataServiceImpl(
            StockRepository stockRepository,
            StockPriceHistoryRepository stockPriceHistoryRepository) {
        this.stockRepository = stockRepository;
        this.stockPriceHistoryRepository = stockPriceHistoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "market-data", key = "#pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort.toString()")
    public Page<StockResponse> getAllStocks(Pageable pageable) {
        return stockRepository.findAll(pageable).map(StockMapper::toStockResponse);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "stock-details", key = "#symbol.toUpperCase()", sync = true)
    public StockResponse getBySymbol(String symbol) {
        Stock stock = stockRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Stock not found with symbol: " + symbol));
        return StockMapper.toStockResponse(stock);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "stock-search", key = "#query.toLowerCase() + ':' + #pageable.pageNumber + ':' + #pageable.pageSize")
    @Observed(name = "market.search")
    @RateLimiter(name = "marketSearch")
    public Page<StockSearchResponse> searchStocks(String query, Pageable pageable) {
        return stockRepository.findBySymbolContainingIgnoreCaseOrCompanyNameContainingIgnoreCase(query, query, pageable)
                .map(StockMapper::toStockSearchResponse);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "market-data", key = "'top-gainers'")
    public List<TopGainerResponse> getTopGainers() {
        List<Stock> stocks = stockRepository.findByIsActiveTrue();
        return stocks.stream()
                .map(StockMapper::toTopGainerResponse)
                .sorted((a, b) -> b.percentChange().compareTo(a.percentChange()))
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "market-data", key = "'top-losers'")
    public List<TopLoserResponse> getTopLosers() {
        List<Stock> stocks = stockRepository.findByIsActiveTrue();
        return stocks.stream()
                .map(StockMapper::toTopLoserResponse)
                .sorted((a, b) -> a.percentChange().compareTo(b.percentChange()))
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VolumeShockerResponse> getVolumeShockers() {
        List<Stock> stocks = stockRepository.findByIsActiveTrue();
        return stocks.stream()
                .map(StockMapper::toVolumeShockerResponse)
                .sorted((a, b) -> b.volume().compareTo(a.volume()))
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllSectors() {
        return stockRepository.findDistinctSectors();
    }

    @Override
    @Transactional(readOnly = true)
    public MarketSnapshotResponse getMarketSnapshot() {
        List<Stock> stocks = stockRepository.findByIsActiveTrue();
        long total = stocks.size();

        String highestVolume = stocks.stream()
                .max((a, b) -> a.getVolume().compareTo(b.getVolume()))
                .map(Stock::getSymbol)
                .orElse("N/A");

        String topGainer = getTopGainers().stream()
                .findFirst()
                .map(TopGainerResponse::symbol)
                .orElse("N/A");

        String topLoser = getTopLosers().stream()
                .findFirst()
                .map(TopLoserResponse::symbol)
                .orElse("N/A");

        boolean open = stocks.stream().anyMatch(s -> s.getMarketStatus() == MarketStatus.OPEN);

        return new MarketSnapshotResponse(total, topGainer, topLoser, highestVolume, open);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "market-overview", key = "'overview'", sync = true)
    public MarketOverviewResponse getMarketOverview() {
        List<Stock> stocks = stockRepository.findByIsActiveTrue();
        long total = stocks.size();
        long gainers = 0;
        long losers = 0;
        long unchanged = 0;
        BigDecimal totalMarketCap = BigDecimal.ZERO;

        for (Stock stock : stocks) {
            if (stock.getMarketCap() != null) {
                totalMarketCap = totalMarketCap.add(stock.getMarketCap());
            }
            BigDecimal current = stock.getCurrentPrice();
            BigDecimal prev = stock.getPreviousClose();
            if (prev == null || current.compareTo(prev) == 0) {
                unchanged++;
            } else if (current.compareTo(prev) > 0) {
                gainers++;
            } else {
                losers++;
            }
        }

        String marketStatusStr = "CLOSED";
        if (stocks.stream().anyMatch(s -> s.getMarketStatus() == MarketStatus.OPEN)) {
            marketStatusStr = "OPEN";
        } else if (stocks.stream().anyMatch(s -> s.getMarketStatus() == MarketStatus.PRE_OPEN)) {
            marketStatusStr = "PRE_OPEN";
        } else if (stocks.stream().anyMatch(s -> s.getMarketStatus() == MarketStatus.AFTER_HOURS)) {
            marketStatusStr = "AFTER_HOURS";
        }

        return new MarketOverviewResponse(marketStatusStr, total, gainers, losers, unchanged, totalMarketCap);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StockHistoryResponse> getStockHistory(String symbol, Pageable pageable) {
        Stock stock = stockRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Stock not found with symbol: " + symbol));
        return stockPriceHistoryRepository.findByStockId(stock.getId(), pageable)
                .map(StockMapper::toStockHistoryResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stock> getRawStocks() {
        return stockRepository.findByIsActiveTrue();
    }
}
