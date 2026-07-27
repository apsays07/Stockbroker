package com.riseup.backend.watchlist.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.security.model.UserPrincipal;
import com.riseup.backend.watchlist.dto.request.AddWatchlistRequest;
import com.riseup.backend.watchlist.dto.response.WatchlistCheckResponse;
import com.riseup.backend.watchlist.dto.response.WatchlistCountResponse;
import com.riseup.backend.watchlist.dto.response.WatchlistResponse;
import com.riseup.backend.watchlist.dto.response.WatchlistSummaryResponse;
import com.riseup.backend.watchlist.service.WatchlistService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/watchlist")
@Tag(name = "Watchlist", description = "Endpoints for user watchlist management")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @PostMapping
    @Operation(summary = "Add Stock to Watchlist", description = "Adds a stock to the user's watchlist by its symbol")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Stock successfully added to watchlist"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input or stock already in watchlist"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<WatchlistResponse>> addStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddWatchlistRequest request) {
        WatchlistResponse response = watchlistService.addStock(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Stock added to watchlist"));
    }

    @GetMapping
    @Operation(summary = "Get Watchlist", description = "Retrieves a paginated list of all stocks in the user's watchlist")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Watchlist successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<Page<WatchlistResponse>>> getWatchlist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC, size = 20) Pageable pageable) {
        Page<WatchlistResponse> watchlist = watchlistService.getWatchlist(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(watchlist, "Watchlist retrieved successfully"));
    }

    @DeleteMapping("/{symbol}")
    @Operation(summary = "Remove Stock from Watchlist", description = "Removes a stock from the user's watchlist by its symbol")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Stock successfully removed from watchlist"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Stock not found in watchlist")
    })
    public ResponseEntity<ApiResponse<Void>> removeStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String symbol) {
        watchlistService.removeStock(principal.getId(), symbol);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Stock removed from watchlist successfully"));
    }

    @GetMapping("/check/{symbol}")
    @Operation(summary = "Check Stock in Watchlist", description = "Verifies if a specific stock symbol exists in the user's watchlist")
    public ResponseEntity<ApiResponse<WatchlistCheckResponse>> checkStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String symbol) {
        boolean exists = watchlistService.isInWatchlist(principal.getId(), symbol);
        return ResponseEntity.ok(ApiResponse.success(new WatchlistCheckResponse(exists), "Watchlist stock presence verified"));
    }

    @GetMapping("/count")
    @Operation(summary = "Get Watchlist Count", description = "Retrieves the total count of items in the user's watchlist")
    public ResponseEntity<ApiResponse<WatchlistCountResponse>> countWatchlist(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = watchlistService.countWatchlist(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new WatchlistCountResponse(count), "Watchlist count retrieved successfully"));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get Watchlist Summary", description = "Retrieves aggregated statistics and details for user's watchlist")
    public ResponseEntity<ApiResponse<WatchlistSummaryResponse>> getWatchlistSummary(
            @AuthenticationPrincipal UserPrincipal principal) {
        WatchlistSummaryResponse summary = watchlistService.getWatchlistSummary(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(summary, "Watchlist summary statistics retrieved successfully"));
    }
}
