package com.riseup.backend.dashboard.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.dashboard.dto.response.*;
import com.riseup.backend.dashboard.service.DashboardService;
import com.riseup.backend.security.model.UserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard Analytics", description = "Endpoints for retrieving user dashboard insights, portfolio allocation, performance history, and trade analytics")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get Dashboard Summary", description = "Retrieves an aggregated summary of the user's wallet balances, holdings value, and performance stats")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard summary retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary(
            @AuthenticationPrincipal UserPrincipal principal) {
        DashboardSummaryResponse response = dashboardService.getDashboardSummary(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Dashboard summary retrieved successfully"));
    }

    @GetMapping("/counts")
    @Operation(summary = "Get Dashboard Counts", description = "Retrieves total counts of watchlist items, orders, trades, and active alerts")
    public ResponseEntity<ApiResponse<DashboardCountsResponse>> getCounts(
            @AuthenticationPrincipal UserPrincipal principal) {
        DashboardCountsResponse response = dashboardService.getDashboardCounts(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Dashboard counts retrieved successfully"));
    }

    @GetMapping("/performance")
    @Operation(summary = "Get Portfolio Performance", description = "Retrieves historical valuation trends of the user's portfolio")
    public ResponseEntity<ApiResponse<List<PortfolioPerformanceResponse>>> getPerformance(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<PortfolioPerformanceResponse> response = dashboardService.getPortfolioPerformance(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Portfolio performance retrieved successfully"));
    }

    @GetMapping("/sectors")
    @Operation(summary = "Get Sector Allocation", description = "Retrieves percentage distribution of investments across different industrial sectors")
    public ResponseEntity<ApiResponse<List<SectorAllocationResponse>>> getSectors(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<SectorAllocationResponse> response = dashboardService.getSectorAllocation(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Sector allocation retrieved successfully"));
    }

    @GetMapping("/top-performers")
    @Operation(summary = "Get Top Performers", description = "Retrieves the user's top performing stock holdings sorted by profit percentage")
    public ResponseEntity<ApiResponse<List<TopPerformerResponse>>> getTopPerformers(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<TopPerformerResponse> response = dashboardService.getTopPerformers(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Top performers retrieved successfully"));
    }

    @GetMapping("/top-losers")
    @Operation(summary = "Get Top Losers", description = "Retrieves the user's worst performing stock holdings sorted by loss percentage")
    public ResponseEntity<ApiResponse<List<TopPerformerResponse>>> getTopLosers(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<TopPerformerResponse> response = dashboardService.getTopLosers(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Top losers retrieved successfully"));
    }

    @GetMapping("/trade-analytics")
    @Operation(summary = "Get Trade Analytics", description = "Retrieves detailed trading metrics like total trade count, win/loss ratio, and average trade size")
    public ResponseEntity<ApiResponse<TradeAnalyticsResponse>> getTradeAnalytics(
            @AuthenticationPrincipal UserPrincipal principal) {
        TradeAnalyticsResponse response = dashboardService.getTradeAnalytics(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Trade analytics retrieved successfully"));
    }
}
