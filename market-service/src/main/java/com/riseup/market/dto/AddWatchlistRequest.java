package com.riseup.market.dto;

import jakarta.validation.constraints.NotBlank;

public record AddWatchlistRequest(
    @NotBlank(message = "Stock symbol is required")
    String symbol
) {}
