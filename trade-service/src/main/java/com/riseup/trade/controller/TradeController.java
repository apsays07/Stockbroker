package com.riseup.trade.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.trade.dto.TradeExecutionResponse;
import com.riseup.trade.dto.TradeHistoryResponse;
import com.riseup.trade.security.UserPrincipal;
import com.riseup.trade.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping({"/api/v1/trades", "/api/trades"})
@Tag(name = "Trade Execution API", description = "Endpoints for retrieving trade executions and user trade history")
@Slf4j
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @GetMapping("/ref/{transactionReference}")
    @Operation(summary = "Get trade execution by reference ID")
    public ResponseEntity<ApiResponse<TradeExecutionResponse>> getTradeByReference(
            @PathVariable String transactionReference) {
        log.info("REST: get trade execution by ref: {}", transactionReference);
        TradeExecutionResponse response = tradeService.getTradeByReference(transactionReference);
        return ResponseEntity.ok(ApiResponse.success(response, "Trade execution fetched successfully"));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get trade executions for a specific user")
    public ResponseEntity<ApiResponse<List<TradeHistoryResponse>>> getTradesForUser(
            @PathVariable UUID userId) {
        log.info("REST: get trade history for user: {}", userId);
        List<TradeHistoryResponse> response = tradeService.getTradeHistoryForUser(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "User trade history fetched successfully"));
    }

    @GetMapping("/history")
    @Operation(summary = "Get trade history for the currently authenticated user")
    public ResponseEntity<ApiResponse<List<TradeHistoryResponse>>> getAuthenticatedUserHistory(
            @AuthenticationPrincipal UserPrincipal principal) {
        log.info("REST: get trade history for authenticated user: {}", principal.getId());
        List<TradeHistoryResponse> response = tradeService.getTradeHistoryForUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Trade history fetched successfully"));
    }

    @GetMapping
    @Operation(summary = "Get paginated trade executions (admin / audit)")
    public ResponseEntity<ApiResponse<Page<TradeExecutionResponse>>> getPaginatedTrades(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("REST: get paginated trade executions page={}, size={}", page, size);
        Page<TradeExecutionResponse> response = tradeService.getPaginatedTrades(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return ResponseEntity.ok(ApiResponse.success(response, "Paginated trades fetched successfully"));
    }
}
