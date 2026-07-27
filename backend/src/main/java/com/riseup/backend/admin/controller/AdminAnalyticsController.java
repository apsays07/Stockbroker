package com.riseup.backend.admin.controller;

import com.riseup.backend.admin.dto.AdminTradingAnalyticsResponse;
import com.riseup.backend.admin.dto.AdminUserAnalyticsResponse;
import com.riseup.backend.admin.service.AdminAnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Panel", description = "Endpoints for platform administration and analytics")
public class AdminAnalyticsController {

    private final AdminAnalyticsService analyticsService;

    public AdminAnalyticsController(AdminAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/trading")
    @Operation(summary = "Get Trading Analytics", description = "Retrieves aggregate platform trading volumes, total trades executed, and success rates (Admin only)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trading statistics retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied / admin role required")
    })
    public ResponseEntity<AdminTradingAnalyticsResponse> getTradingStatistics() {
        return ResponseEntity.ok(analyticsService.getTradingStatistics());
    }

    @GetMapping("/users")
    @Operation(summary = "Get User Analytics", description = "Retrieves registration counts, active status ratios, and login activity metrics (Admin only)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User statistics retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied / admin role required")
    })
    public ResponseEntity<AdminUserAnalyticsResponse> getUserStatistics() {
        return ResponseEntity.ok(analyticsService.getUserStatistics());
    }
}
