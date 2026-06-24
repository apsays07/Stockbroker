package com.riseup.backend.portfolio.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.security.model.UserPrincipal;
import com.riseup.backend.portfolio.dto.response.HoldingResponse;
import com.riseup.backend.portfolio.dto.response.PortfolioCountResponse;
import com.riseup.backend.portfolio.dto.response.PortfolioSummaryResponse;
import com.riseup.backend.portfolio.service.PortfolioService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<HoldingResponse>>> getPortfolio(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<HoldingResponse> response = portfolioService.getPortfolio(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Portfolio holdings retrieved successfully"));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<PortfolioSummaryResponse>> getSummary(
            @AuthenticationPrincipal UserPrincipal principal) {
        PortfolioSummaryResponse response = portfolioService.getSummary(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Portfolio summary statistics retrieved successfully"));
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<PortfolioCountResponse>> getHoldingCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = portfolioService.getHoldingCount(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new PortfolioCountResponse(count), "Portfolio holdings count retrieved successfully"));
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<ApiResponse<HoldingResponse>> getHolding(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String symbol) {
        HoldingResponse response = portfolioService.getHolding(principal.getId(), symbol);
        return ResponseEntity.ok(ApiResponse.success(response, "Holding details retrieved successfully"));
    }

}
