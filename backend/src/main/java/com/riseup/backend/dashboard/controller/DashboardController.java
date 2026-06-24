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

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary(
            @AuthenticationPrincipal UserPrincipal principal) {
        DashboardSummaryResponse response = dashboardService.getDashboardSummary(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Dashboard summary retrieved successfully"));
    }

    @GetMapping("/counts")
    public ResponseEntity<ApiResponse<DashboardCountsResponse>> getCounts(
            @AuthenticationPrincipal UserPrincipal principal) {
        DashboardCountsResponse response = dashboardService.getDashboardCounts(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Dashboard counts retrieved successfully"));
    }

    @GetMapping("/performance")
    public ResponseEntity<ApiResponse<List<PortfolioPerformanceResponse>>> getPerformance(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<PortfolioPerformanceResponse> response = dashboardService.getPortfolioPerformance(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Portfolio performance retrieved successfully"));
    }

    @GetMapping("/sectors")
    public ResponseEntity<ApiResponse<List<SectorAllocationResponse>>> getSectors(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<SectorAllocationResponse> response = dashboardService.getSectorAllocation(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Sector allocation retrieved successfully"));
    }

    @GetMapping("/top-performers")
    public ResponseEntity<ApiResponse<List<TopPerformerResponse>>> getTopPerformers(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<TopPerformerResponse> response = dashboardService.getTopPerformers(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Top performers retrieved successfully"));
    }

    @GetMapping("/top-losers")
    public ResponseEntity<ApiResponse<List<TopPerformerResponse>>> getTopLosers(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<TopPerformerResponse> response = dashboardService.getTopLosers(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Top losers retrieved successfully"));
    }

    @GetMapping("/trade-analytics")
    public ResponseEntity<ApiResponse<TradeAnalyticsResponse>> getTradeAnalytics(
            @AuthenticationPrincipal UserPrincipal principal) {
        TradeAnalyticsResponse response = dashboardService.getTradeAnalytics(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Trade analytics retrieved successfully"));
    }
}
