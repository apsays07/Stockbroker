package com.riseup.backend.watchlist.service;

import com.riseup.backend.watchlist.dto.request.AddWatchlistRequest;
import com.riseup.backend.watchlist.dto.response.WatchlistResponse;
import com.riseup.backend.watchlist.dto.response.WatchlistSummaryResponse;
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
