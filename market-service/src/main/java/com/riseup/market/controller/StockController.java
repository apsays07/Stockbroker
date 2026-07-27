package com.riseup.market.controller;

import com.riseup.market.dto.*;
import com.riseup.market.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stocks")
@RequiredArgsConstructor
@Slf4j
public class StockController {

    private final StockService stockService;

    @GetMapping
    public ResponseEntity<Page<StockResponse>> getAllStocks(Pageable pageable) {
        log.info("Request to fetch all active stocks with paging");
        Page<StockResponse> response = stockService.getAllStocks(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<StockResponse> getBySymbol(@PathVariable String symbol) {
        log.info("Request to fetch stock by symbol: {}", symbol);
        StockResponse response = stockService.getBySymbol(symbol);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<StockSearchResponse>> searchStocks(
            @RequestParam String q,
            Pageable pageable) {
        log.info("Request to search stocks with keyword: {}", q);
        Page<StockSearchResponse> response = stockService.searchStocks(q, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sectors")
    public ResponseEntity<List<String>> getAllSectors() {
        log.info("Request to fetch all distinct sectors");
        List<String> response = stockService.getAllSectors();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/gainers")
    public ResponseEntity<List<TopGainerResponse>> getTopGainers() {
        log.info("Request to fetch top 10 stock gainers");
        List<TopGainerResponse> response = stockService.getTopGainers();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/losers")
    public ResponseEntity<List<TopLoserResponse>> getTopLosers() {
        log.info("Request to fetch top 10 stock losers");
        List<TopLoserResponse> response = stockService.getTopLosers();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/shockers")
    public ResponseEntity<List<VolumeShockerResponse>> getVolumeShockers() {
        log.info("Request to fetch top 10 volume shockers");
        List<VolumeShockerResponse> response = stockService.getVolumeShockers();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{symbol}/history")
    public ResponseEntity<Page<StockHistoryResponse>> getStockHistory(
            @PathVariable String symbol,
            Pageable pageable) {
        log.info("Request to fetch history for stock: {}", symbol);
        Page<StockHistoryResponse> response = stockService.getStockHistory(symbol, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/snapshot")
    public ResponseEntity<MarketSnapshotResponse> getMarketSnapshot() {
        log.info("Request to fetch high-level market snapshot summary");
        MarketSnapshotResponse response = stockService.getMarketSnapshot();
        return ResponseEntity.ok(response);
    }
}
