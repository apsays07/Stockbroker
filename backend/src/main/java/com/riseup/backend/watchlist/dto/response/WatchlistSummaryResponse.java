package com.riseup.backend.watchlist.dto.response;

public record WatchlistSummaryResponse(
    long count,
    String topPerformer,
    String worstPerformer
) {}
