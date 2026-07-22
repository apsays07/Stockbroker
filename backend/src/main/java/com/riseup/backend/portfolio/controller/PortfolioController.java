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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/portfolio")
@Tag(name = "Portfolio", description = "Endpoints for managing user stock holdings, portfolio valuation, and performance stats")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping
    @Operation(summary = "Get Portfolio Holdings", description = "Retrieves a paginated list of all stock holdings currently owned by the user")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Portfolio holdings successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<Page<HoldingResponse>>> getPortfolio(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<HoldingResponse> response = portfolioService.getPortfolio(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Portfolio holdings retrieved successfully"));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get Portfolio Summary", description = "Retrieves aggregated portfolio statistics like total invested value, current market value, and net profit/loss")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Portfolio summary statistics successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<PortfolioSummaryResponse>> getSummary(
            @AuthenticationPrincipal UserPrincipal principal) {
        PortfolioSummaryResponse response = portfolioService.getSummary(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Portfolio summary statistics retrieved successfully"));
    }

    @GetMapping("/count")
    @Operation(summary = "Get Holdings Count", description = "Retrieves the total number of distinct stock holdings owned by the user")
    public ResponseEntity<ApiResponse<PortfolioCountResponse>> getHoldingCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = portfolioService.getHoldingCount(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new PortfolioCountResponse(count), "Portfolio holdings count retrieved successfully"));
    }

    @GetMapping("/{symbol}")
    @Operation(summary = "Get Specific Holding", description = "Retrieves holding details (average purchase price, quantity, profit/loss) for a single stock symbol")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Holding details successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User does not own holdings for this symbol")
    })
    public ResponseEntity<ApiResponse<HoldingResponse>> getHolding(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String symbol) {
        HoldingResponse response = portfolioService.getHolding(principal.getId(), symbol);
        return ResponseEntity.ok(ApiResponse.success(response, "Holding details retrieved successfully"));
    }
}
