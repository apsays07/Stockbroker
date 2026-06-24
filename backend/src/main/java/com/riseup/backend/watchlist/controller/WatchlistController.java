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

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WatchlistResponse>> addStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddWatchlistRequest request) {
        WatchlistResponse response = watchlistService.addStock(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Stock added to watchlist"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<WatchlistResponse>>> getWatchlist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC, size = 20) Pageable pageable) {
        Page<WatchlistResponse> watchlist = watchlistService.getWatchlist(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(watchlist, "Watchlist retrieved successfully"));
    }

    @DeleteMapping("/{symbol}")
    public ResponseEntity<ApiResponse<Void>> removeStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String symbol) {
        watchlistService.removeStock(principal.getId(), symbol);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Stock removed from watchlist successfully"));
    }

    @GetMapping("/check/{symbol}")
    public ResponseEntity<ApiResponse<WatchlistCheckResponse>> checkStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String symbol) {
        boolean exists = watchlistService.isInWatchlist(principal.getId(), symbol);
        return ResponseEntity.ok(ApiResponse.success(new WatchlistCheckResponse(exists), "Watchlist stock presence verified"));
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<WatchlistCountResponse>> countWatchlist(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = watchlistService.countWatchlist(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new WatchlistCountResponse(count), "Watchlist count retrieved successfully"));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<WatchlistSummaryResponse>> getWatchlistSummary(
            @AuthenticationPrincipal UserPrincipal principal) {
        WatchlistSummaryResponse summary = watchlistService.getWatchlistSummary(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(summary, "Watchlist summary statistics retrieved successfully"));
    }
}
