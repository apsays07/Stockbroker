package com.riseup.backend.watchlist.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AddWatchlistRequest(
    @NotBlank(message = "Stock symbol is required")
    String symbol
) {}
