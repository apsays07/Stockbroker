package com.riseup.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.model.IndexData;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.github.resilience4j.retry.RetryRegistry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
public class YahooFinanceClient {

    private final Tracer tracer;
    private final RetryRegistry retryRegistry;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();

    @Autowired
    public YahooFinanceClient(Tracer tracer, @Autowired(required = false) RetryRegistry retryRegistry) {
        this.tracer = tracer;
        this.retryRegistry = retryRegistry;
    }

    @PostConstruct
    public void registerRetryListener() {
        if (retryRegistry != null) {
            try {
                retryRegistry.retry("marketData").getEventPublisher().onRetry(event -> {
                    log.warn("Resilience4j marketData Retry triggered: attempt {}", event.getNumberOfRetryAttempts());
                    Span current = tracer.currentSpan();
                    if (current != null) {
                        current.event("resilience4j.retry.attempt_" + event.getNumberOfRetryAttempts());
                        current.tag("resilience4j.retry.attempt", String.valueOf(event.getNumberOfRetryAttempts()));
                    }
                });
            } catch (Exception e) {
                log.warn("Could not register retry listener for marketData: {}", e.getMessage());
            }
        }
    }

    @CircuitBreaker(name = "marketData")
    @TimeLimiter(name = "marketData")
    public CompletableFuture<Map<String, IndexData>> fetchFromYahooFinance(Map<String, String> symbols, Map<String, String> symbolToName) {
        return CompletableFuture.supplyAsync(() -> {
            Span childSpan = tracer.nextSpan().name("yahoo-finance.fetch").start();
            long start = System.currentTimeMillis();
            try (Tracer.SpanInScope ws = tracer.withSpan(childSpan)) {
                String symbolsParam = String.join(",", symbols.values()).replace("^", "%5E");
                String url = "https://query1.finance.yahoo.com/v7/finance/quote?symbols=" + symbolsParam;
                childSpan.tag("http.url", url);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                        .timeout(Duration.ofSeconds(4))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                long responseTime = System.currentTimeMillis() - start;
                childSpan.tag("http.status_code", String.valueOf(response.statusCode()));
                childSpan.tag("http.response_time_ms", String.valueOf(responseTime));

                if (response.statusCode() != 200) {
                    throw new RuntimeException("HTTP Error " + response.statusCode());
                }

                JsonNode root = objectMapper.readTree(response.body());
                JsonNode result = root.path("quoteResponse").path("result");

                if (result.isArray() && result.size() > 0) {
                    Map<String, IndexData> updated = new HashMap<>();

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
                        log.debug("Successfully updated indices from Yahoo Finance");
                        return updated;
                    }
                }
                throw new RuntimeException("Empty/Invalid response body");
            } catch (Exception e) {
                childSpan.error(e);
                childSpan.tag("error", "true");
                childSpan.tag("error.message", e.getMessage());
                throw new RuntimeException(e);
            } finally {
                childSpan.end();
            }
        });
    }
}
