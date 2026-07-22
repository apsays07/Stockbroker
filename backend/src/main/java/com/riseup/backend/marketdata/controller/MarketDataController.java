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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@Tag(name = "Market Data", description = "Endpoints for retrieving stock quotes, historical data, search, and market gainers/losers")
public class MarketDataController {

    private final MarketDataService marketDataService;

    public MarketDataController(MarketDataService marketDataService) {
        this.marketDataService = marketDataService;
    }

    @GetMapping
    @Operation(summary = "Get All Stocks", description = "Retrieves a paginated list of all stocks available on the platform")
    public ResponseEntity<ApiResponse<Page<StockResponse>>> getAllStocks(Pageable pageable) {
        Page<StockResponse> result = marketDataService.getAllStocks(pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Stock list retrieved successfully"));
    }

    @GetMapping("/{symbol}")
    @Operation(summary = "Get Stock by Symbol", description = "Retrieves current price and trading metrics for a given stock symbol")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Stock details successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Stock symbol not found")
    })
    public ResponseEntity<ApiResponse<StockResponse>> getStockBySymbol(@PathVariable String symbol) {
        StockResponse response = marketDataService.getBySymbol(symbol);
        return ResponseEntity.ok(ApiResponse.success(response, "Stock details retrieved successfully"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search Stocks", description = "Searches stocks matching the query string in symbol or company name")
    public ResponseEntity<ApiResponse<Page<StockSearchResponse>>> searchStocks(
            @RequestParam("q") String query, Pageable pageable) {
        Page<StockSearchResponse> result = marketDataService.searchStocks(query, pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Stock search results retrieved successfully"));
    }

    @GetMapping("/sectors")
    @Operation(summary = "Get All Sectors", description = "Retrieves unique sector names across all listed stocks")
    public ResponseEntity<ApiResponse<List<String>>> getAllSectors() {
        List<String> sectors = marketDataService.getAllSectors();
        return ResponseEntity.ok(ApiResponse.success(sectors, "Sectors list retrieved successfully"));
    }

    @GetMapping("/top-gainers")
    @Operation(summary = "Get Top Gainers", description = "Retrieves list of top 5 daily percentage gainers")
    public ResponseEntity<ApiResponse<List<TopGainerResponse>>> getTopGainers() {
        List<TopGainerResponse> gainers = marketDataService.getTopGainers();
        return ResponseEntity.ok(ApiResponse.success(gainers, "Top gainers list retrieved successfully"));
    }

    @GetMapping("/top-losers")
    @Operation(summary = "Get Top Losers", description = "Retrieves list of top 5 daily percentage losers")
    public ResponseEntity<ApiResponse<List<TopLoserResponse>>> getTopLosers() {
        List<TopLoserResponse> losers = marketDataService.getTopLosers();
        return ResponseEntity.ok(ApiResponse.success(losers, "Top losers list retrieved successfully"));
    }

    @GetMapping("/volume-shockers")
    @Operation(summary = "Get Volume Shockers", description = "Retrieves stocks with high trading volume anomalies")
    public ResponseEntity<ApiResponse<List<VolumeShockerResponse>>> getVolumeShockers() {
        List<VolumeShockerResponse> shockers = marketDataService.getVolumeShockers();
        return ResponseEntity.ok(ApiResponse.success(shockers, "Volume shockers list retrieved successfully"));
    }

    @GetMapping("/market-snapshot")
    @Operation(summary = "Get Market Snapshot", description = "Aggregated trading activity, top gainers/losers overview")
    public ResponseEntity<ApiResponse<MarketSnapshotResponse>> getMarketSnapshot() {
        MarketSnapshotResponse snapshot = marketDataService.getMarketSnapshot();
        return ResponseEntity.ok(ApiResponse.success(snapshot, "Market snapshot retrieved successfully"));
    }

    @GetMapping("/market-overview")
    @Operation(summary = "Get Market Overview", description = "Basic metrics of market index and trading status")
    public ResponseEntity<ApiResponse<MarketOverviewResponse>> getMarketOverview() {
        MarketOverviewResponse overview = marketDataService.getMarketOverview();
        return ResponseEntity.ok(ApiResponse.success(overview, "Market overview retrieved successfully"));
    }

    @GetMapping("/{symbol}/history")
    @Operation(summary = "Get Stock History", description = "Retrieves historical price records for a given stock symbol")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Historical details successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Stock symbol not found")
    })
    public ResponseEntity<ApiResponse<Page<StockHistoryResponse>>> getStockHistory(
            @PathVariable String symbol,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        int finalSize = Math.min(size, 500);
        PageRequest pageRequest = PageRequest.of(page, finalSize, Sort.by("recordedAt").descending());
        Page<StockHistoryResponse> result = marketDataService.getStockHistory(symbol, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(result, "Historical price details retrieved successfully"));
    }

    public record RemoteStockDto(
            String symbol,
            java.math.BigDecimal currentPrice,
            Long volume
    ) {}

    @GetMapping("/reconciliation")
    @Operation(summary = "Reconciliation Data", description = "Endpoint utilized by market-service to verify database replica integrity")
    public ResponseEntity<List<RemoteStockDto>> getReconciliationData() {
        List<RemoteStockDto> list = marketDataService.getRawStocks().stream()
                .map(stock -> new RemoteStockDto(stock.getSymbol(), stock.getCurrentPrice(), stock.getVolume()))
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(list);
    }
}
