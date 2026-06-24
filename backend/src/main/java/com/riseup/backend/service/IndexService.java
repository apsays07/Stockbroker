package com.riseup.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.model.IndexData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class IndexService {

    private static final Logger log = LoggerFactory.getLogger(IndexService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();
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

    public IndexService() {
        // Initialize current state with baselines
        BASELINES.forEach((name, val) -> 
            currentData.put(name, new IndexData(val, 0.0, 0.0))
        );
    }

    public Map<String, IndexData> getIndicesData() {
        return new HashMap<>(currentData);
    }

    @Scheduled(fixedRate = 5000)
    public void updateIndices() {
        try {
            fetchFromYahooFinance();
        } catch (Exception e) {
            log.warn("⚠️ Yahoo Finance fetch failed ({}), using simulated mock fluctuations instead.", e.getMessage());
            simulateFluctuations();
        }
    }

    private void fetchFromYahooFinance() throws Exception {
        String symbolsParam = String.join(",", SYMBOLS.values()).replace("^", "%5E");
        String url = "https://query1.finance.yahoo.com/v7/finance/quote?symbols=" + symbolsParam;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .timeout(Duration.ofSeconds(4))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("HTTP Error " + response.statusCode());
        }

        JsonNode root = objectMapper.readTree(response.body());
        JsonNode result = root.path("quoteResponse").path("result");

        if (result.isArray() && result.size() > 0) {
            Map<String, IndexData> updated = new HashMap<>();
            
            // Map Yahoo symbols back to our names
            Map<String, String> symbolToName = new HashMap<>();
            SYMBOLS.forEach((name, sym) -> symbolToName.put(sym, name));

            for (JsonNode node : result) {
                String sym = node.path("symbol").asText();
                String name = symbolToName.get(sym);
                
                if (name != null) {
                    double price = node.path("regularMarketPrice").asDouble();
                    double change = node.path("regularMarketChange").asDouble();
                    double percent = node.path("regularMarketChangePercent").asDouble();
                    
                    updated.put(name, new IndexData(price, change, percent));
                }
            }

            if (!updated.isEmpty()) {
                currentData.putAll(updated);
                log.debug("Successfully updated indices from Yahoo Finance");
                return;
            }
        }
        throw new RuntimeException("Empty/Invalid response body");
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
