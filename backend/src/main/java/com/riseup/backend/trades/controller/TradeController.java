package com.riseup.backend.trades.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.security.model.UserPrincipal;
import com.riseup.backend.trades.dto.request.BuyStockRequest;
import com.riseup.backend.trades.dto.request.SellStockRequest;
import com.riseup.backend.trades.dto.response.*;
import com.riseup.backend.trades.service.TradeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/trades")
@Tag(name = "Trading Engine", description = "Endpoints for executing and tracking trades")
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PostMapping("/buy")
    @Operation(summary = "Buy Stock", description = "Executes a market buy order for a stock symbol")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Buy trade executed successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid trade details / Insufficient funds"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<TradeResponse>> buyStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BuyStockRequest request) {
        TradeResponse response = tradeService.buyStock(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Trade executed successfully"));
    }

    @PostMapping("/sell")
    @Operation(summary = "Sell Stock", description = "Executes a market sell order for a stock symbol")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sell trade executed successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid trade details / Insufficient holdings"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<TradeResponse>> sellStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SellStockRequest request) {
        TradeResponse response = tradeService.sellStock(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Trade executed successfully"));
    }

    @GetMapping("/history")
    @Operation(summary = "Get Trade History", description = "Retrieves a paginated list of trade execution history for the user")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trade history retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<Page<TradeHistoryResponse>>> getTradeHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<TradeHistoryResponse> response = tradeService.getTradeHistory(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Trade history retrieved successfully"));
    }

    @GetMapping("/count")
    @Operation(summary = "Get Trade Count", description = "Retrieves total number of executed trades for the user")
    public ResponseEntity<ApiResponse<TradeCountResponse>> getTradeCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = tradeService.getTradeCount(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new TradeCountResponse(count), "Trade count retrieved successfully"));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get Trade Summary", description = "Retrieves high-level summary of the user's trading activities")
    public ResponseEntity<ApiResponse<TradeSummaryResponse>> getTradeSummary(
            @AuthenticationPrincipal UserPrincipal principal) {
        TradeSummaryResponse response = tradeService.getTradeSummary(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Trade summary retrieved successfully"));
    }
}
