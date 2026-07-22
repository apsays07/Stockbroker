package com.riseup.market.controller;

import com.riseup.market.dto.*;
import com.riseup.market.security.UserPrincipal;
import com.riseup.market.service.WatchlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/watchlist")
@RequiredArgsConstructor
@Slf4j
public class WatchlistController {

    private final WatchlistService watchlistService;

    @PostMapping
    public ResponseEntity<WatchlistResponse> addStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddWatchlistRequest request) {
        log.info("Request to add stock {} to watchlist for user {}", request.symbol(), principal.getId());
        WatchlistResponse response = watchlistService.addStock(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<WatchlistResponse>> getWatchlist(
            @AuthenticationPrincipal UserPrincipal principal,
            Pageable pageable) {
        log.info("Request to fetch watchlist for user {} with paging", principal.getId());
        Page<WatchlistResponse> response = watchlistService.getWatchlist(principal.getId(), pageable);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{symbol}")
    public ResponseEntity<Void> removeStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String symbol) {
        log.info("Request to remove stock {} from watchlist for user {}", symbol, principal.getId());
        watchlistService.removeStock(principal.getId(), symbol);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/check/{symbol}")
    public ResponseEntity<WatchlistCheckResponse> checkStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String symbol) {
        boolean exists = watchlistService.isInWatchlist(principal.getId(), symbol);
        return ResponseEntity.ok(new WatchlistCheckResponse(exists));
    }

    @GetMapping("/count")
    public ResponseEntity<WatchlistCountResponse> getWatchlistCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = watchlistService.countWatchlist(principal.getId());
        return ResponseEntity.ok(new WatchlistCountResponse(count));
    }

    @GetMapping("/summary")
    public ResponseEntity<WatchlistSummaryResponse> getWatchlistSummary(
            @AuthenticationPrincipal UserPrincipal principal) {
        WatchlistSummaryResponse summary = watchlistService.getWatchlistSummary(principal.getId());
        return ResponseEntity.ok(summary);
    }
}
