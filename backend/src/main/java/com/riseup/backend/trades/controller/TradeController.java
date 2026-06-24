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

@RestController
@RequestMapping("/api/trades")
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PostMapping("/buy")
    public ResponseEntity<ApiResponse<TradeResponse>> buyStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BuyStockRequest request) {
        TradeResponse response = tradeService.buyStock(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Trade executed successfully"));
    }

    @PostMapping("/sell")
    public ResponseEntity<ApiResponse<TradeResponse>> sellStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SellStockRequest request) {
        TradeResponse response = tradeService.sellStock(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Trade executed successfully"));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<Page<TradeHistoryResponse>>> getTradeHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<TradeHistoryResponse> response = tradeService.getTradeHistory(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Trade history retrieved successfully"));
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<TradeCountResponse>> getTradeCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = tradeService.getTradeCount(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new TradeCountResponse(count), "Trade count retrieved successfully"));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<TradeSummaryResponse>> getTradeSummary(
            @AuthenticationPrincipal UserPrincipal principal) {
        TradeSummaryResponse response = tradeService.getTradeSummary(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Trade summary retrieved successfully"));
    }
}
