package com.riseup.market.dto;

public record WatchlistSummaryResponse(
    int count,
    String topSymbol,
    String worstSymbol
) {}
