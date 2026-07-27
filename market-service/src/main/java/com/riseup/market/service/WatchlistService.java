package com.riseup.market.service;

import com.riseup.market.dto.AddWatchlistRequest;
import com.riseup.market.dto.WatchlistResponse;
import com.riseup.market.dto.WatchlistSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface WatchlistService {
    WatchlistResponse addStock(UUID userId, AddWatchlistRequest request);
    Page<WatchlistResponse> getWatchlist(UUID userId, Pageable pageable);
    void removeStock(UUID userId, String symbol);
    boolean isInWatchlist(UUID userId, String symbol);
    long countWatchlist(UUID userId);
    WatchlistSummaryResponse getWatchlistSummary(UUID userId);
}
