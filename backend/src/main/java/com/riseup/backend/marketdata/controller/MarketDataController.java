package com.riseup.backend.marketdata.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.marketdata.dto.response.*;
import com.riseup.backend.marketdata.service.MarketDataService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class MarketDataController {

    private final MarketDataService marketDataService;

    public MarketDataController(MarketDataService marketDataService) {
        this.marketDataService = marketDataService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<StockResponse>>> getAllStocks(Pageable pageable) {
        Page<StockResponse> result = marketDataService.getAllStocks(pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Stock list retrieved successfully"));
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<ApiResponse<StockResponse>> getStockBySymbol(@PathVariable String symbol) {
        StockResponse response = marketDataService.getBySymbol(symbol);
        return ResponseEntity.ok(ApiResponse.success(response, "Stock details retrieved successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<StockSearchResponse>>> searchStocks(
            @RequestParam("q") String query, Pageable pageable) {
        Page<StockSearchResponse> result = marketDataService.searchStocks(query, pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Stock search results retrieved successfully"));
    }

    @GetMapping("/sectors")
    public ResponseEntity<ApiResponse<List<String>>> getAllSectors() {
        List<String> sectors = marketDataService.getAllSectors();
        return ResponseEntity.ok(ApiResponse.success(sectors, "Sectors list retrieved successfully"));
    }

    @GetMapping("/top-gainers")
    public ResponseEntity<ApiResponse<List<TopGainerResponse>>> getTopGainers() {
        List<TopGainerResponse> gainers = marketDataService.getTopGainers();
        return ResponseEntity.ok(ApiResponse.success(gainers, "Top gainers list retrieved successfully"));
    }

    @GetMapping("/top-losers")
    public ResponseEntity<ApiResponse<List<TopLoserResponse>>> getTopLosers() {
        List<TopLoserResponse> losers = marketDataService.getTopLosers();
        return ResponseEntity.ok(ApiResponse.success(losers, "Top losers list retrieved successfully"));
    }

    @GetMapping("/volume-shockers")
    public ResponseEntity<ApiResponse<List<VolumeShockerResponse>>> getVolumeShockers() {
        List<VolumeShockerResponse> shockers = marketDataService.getVolumeShockers();
        return ResponseEntity.ok(ApiResponse.success(shockers, "Volume shockers list retrieved successfully"));
    }

    @GetMapping("/market-snapshot")
    public ResponseEntity<ApiResponse<MarketSnapshotResponse>> getMarketSnapshot() {
        MarketSnapshotResponse snapshot = marketDataService.getMarketSnapshot();
        return ResponseEntity.ok(ApiResponse.success(snapshot, "Market snapshot retrieved successfully"));
    }

    @GetMapping("/market-overview")
    public ResponseEntity<ApiResponse<MarketOverviewResponse>> getMarketOverview() {
        MarketOverviewResponse overview = marketDataService.getMarketOverview();
        return ResponseEntity.ok(ApiResponse.success(overview, "Market overview retrieved successfully"));
    }

    @GetMapping("/{symbol}/history")
    public ResponseEntity<ApiResponse<Page<StockHistoryResponse>>> getStockHistory(
            @PathVariable String symbol,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        int finalSize = Math.min(size, 500);
        PageRequest pageRequest = PageRequest.of(page, finalSize, Sort.by("recordedAt").descending());
        Page<StockHistoryResponse> result = marketDataService.getStockHistory(symbol, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(result, "Historical price details retrieved successfully"));
    }
}
