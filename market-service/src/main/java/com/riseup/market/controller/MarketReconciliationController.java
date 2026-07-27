package com.riseup.market.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.market.entity.Stock;
import com.riseup.market.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/market/admin")
@RequiredArgsConstructor
@Slf4j
public class MarketReconciliationController {

    private final StockRepository stockRepository;
    private final DiscoveryClient discoveryClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();

    public record ReconciliationReport(
            int totalLocalStocks,
            int totalRemoteStocks,
            List<String> synchronizedSymbols,
            List<MismatchedStock> mismatches
    ) {}

    public record MismatchedStock(
            String symbol,
            BigDecimal localPrice,
            BigDecimal remotePrice,
            Long localVolume,
            Long remoteVolume,
            String mismatchType
    ) {}

    public record RemoteStockDto(
            String symbol,
            BigDecimal currentPrice,
            Long volume
    ) {}

    @GetMapping("/reconcile")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReconciliationReport> reconcileReplicaData() {
        log.info("Commencing market data replica reconciliation audit...");

        // 1. Fetch remote replica stocks from the backend monolith
        List<ServiceInstance> instances = discoveryClient.getInstances("backend");
        if (instances.isEmpty()) {
            log.error("Reconciliation failed: backend monolith service was not resolved in Eureka");
            return ResponseEntity.internalServerError().build();
        }

        String remoteUrl = instances.get(0).getUri().toString() + "/api/stocks/reconciliation";
        List<RemoteStockDto> remoteStocks = new ArrayList<>();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(remoteUrl))
                    .timeout(Duration.ofSeconds(4))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                remoteStocks = objectMapper.readValue(response.body(), new TypeReference<List<RemoteStockDto>>() {});
            } else {
                log.error("Monolith reconciliation endpoint returned HTTP {}", response.statusCode());
                return ResponseEntity.status(response.statusCode()).build();
            }
        } catch (Exception e) {
            log.error("Failed to query monolith reconciliation endpoint: {}", remoteUrl, e);
            return ResponseEntity.internalServerError().build();
        }

        // 2. Load local stocks
        List<Stock> localStocks = stockRepository.findByIsActiveTrue();

        Map<String, Stock> localMap = localStocks.stream()
                .collect(Collectors.toMap(Stock::getSymbol, Function.identity()));

        Map<String, RemoteStockDto> remoteMap = remoteStocks.stream()
                .collect(Collectors.toMap(RemoteStockDto::symbol, Function.identity()));

        List<String> synchronizedSymbols = new ArrayList<>();
        List<MismatchedStock> mismatches = new ArrayList<>();

        // Check for mismatches
        for (Stock local : localStocks) {
            RemoteStockDto remote = remoteMap.get(local.getSymbol());
            if (remote == null) {
                mismatches.add(new MismatchedStock(
                        local.getSymbol(),
                        local.getCurrentPrice(),
                        null,
                        local.getVolume(),
                        null,
                        "MISSING_IN_REPLICA"
                ));
            } else {
                boolean priceMatch = local.getCurrentPrice().compareTo(remote.currentPrice()) == 0;
                boolean volumeMatch = local.getVolume().equals(remote.volume());

                if (priceMatch && volumeMatch) {
                    synchronizedSymbols.add(local.getSymbol());
                } else {
                    String mismatchType = "";
                    if (!priceMatch && !volumeMatch) {
                        mismatchType = "PRICE_AND_VOLUME_MISMATCH";
                    } else if (!priceMatch) {
                        mismatchType = "PRICE_MISMATCH";
                    } else {
                        mismatchType = "VOLUME_MISMATCH";
                    }
                    mismatches.add(new MismatchedStock(
                            local.getSymbol(),
                            local.getCurrentPrice(),
                            remote.currentPrice(),
                            local.getVolume(),
                            remote.volume(),
                            mismatchType
                    ));
                }
            }
        }

        // Check for stocks existing on remote but not locally
        for (RemoteStockDto remote : remoteStocks) {
            if (!localMap.containsKey(remote.symbol())) {
                mismatches.add(new MismatchedStock(
                        remote.symbol(),
                        null,
                        remote.currentPrice(),
                        null,
                        remote.volume(),
                        "MISSING_LOCALLY"
                ));
            }
        }

        ReconciliationReport report = new ReconciliationReport(
                localStocks.size(),
                remoteStocks.size(),
                synchronizedSymbols,
                mismatches
        );

        log.info("Reconciliation audit complete. Synchronized: {}, Mismatches: {}", 
                synchronizedSymbols.size(), mismatches.size());

        return ResponseEntity.ok(report);
    }
}
