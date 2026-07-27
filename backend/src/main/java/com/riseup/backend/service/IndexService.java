package com.riseup.backend.service;

import com.riseup.backend.model.IndexData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class IndexService {

    private static final Logger log = LoggerFactory.getLogger(IndexService.class);
    private final YahooFinanceClient yahooFinanceClient;
    private final Random random = new Random();

    // Map of name -> symbol for Yahoo Finance query
    private static final Map<String, String> SYMBOLS = Map.of(
            "NIFTY", "^NSEI",
            "SENSEX", "^BSESN",
            "BANKNIFTY", "^NSEBANK",
            "MIDCPNIFTY", "^NSEMDCP50",
            "FINNIFTY", "^NSEFIN",
            "BANKEX", "^BSEBANK"
    );

    // Baseline reference values for fallback/initial state
    private static final Map<String, Double> BASELINES = Map.of(
            "NIFTY", 22450.35,
            "SENSEX", 74210.10,
            "BANKNIFTY", 47120.80,
            "MIDCPNIFTY", 13813.10,
            "FINNIFTY", 27565.00,
            "BANKEX", 61120.45
    );

    // Current state containing latest quotes
    private final Map<String, IndexData> currentData = new ConcurrentHashMap<>();
    private final Map<String, String> symbolToName = new HashMap<>();

    public IndexService(YahooFinanceClient yahooFinanceClient) {
        this.yahooFinanceClient = yahooFinanceClient;
        // Initialize current state with baselines
        BASELINES.forEach((name, val) -> 
            currentData.put(name, new IndexData(val, 0.0, 0.0))
        );
        SYMBOLS.forEach((name, sym) -> symbolToName.put(sym, name));
    }

    @Cacheable(value = "market-data", key = "'indices'")
    public Map<String, IndexData> getIndicesData() {
        return new HashMap<>(currentData);
    }

    @Scheduled(fixedRate = 5000)
    @CacheEvict(value = "market-data", key = "'indices'")
    public void updateIndices() {
        try {
            Map<String, IndexData> updated = yahooFinanceClient.fetchFromYahooFinance(SYMBOLS, symbolToName).get();
            currentData.putAll(updated);
        } catch (Exception e) {
            log.warn("⚠️ Yahoo Finance fetch failed ({}), using simulated mock fluctuations instead.", e.getMessage());
            simulateFluctuations();
        }
    }

    private void simulateFluctuations() {
        currentData.forEach((name, data) -> {
            double baseline = BASELINES.getOrDefault(name, data.value());
            
            // Generate a small fluctuation percentage (-0.15% to +0.15%)
            double percentChange = (random.nextDouble() * 0.3) - 0.15;
            double priceChange = data.value() * (percentChange / 100.0);
            
            double newValue = Math.max(100.0, data.value() + priceChange);
            double absoluteChange = newValue - baseline;
            double changePercent = (absoluteChange / baseline) * 100.0;
            
            // Round to 2 decimal places
            newValue = Math.round(newValue * 100.0) / 100.0;
            absoluteChange = Math.round(absoluteChange * 100.0) / 100.0;
            changePercent = Math.round(changePercent * 100.0) / 100.0;
 
            currentData.put(name, new IndexData(newValue, absoluteChange, changePercent));
        });
        log.debug("Simulated market fluctuations updated");
    }
}
