package com.riseup.backend.watchlist.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AddWatchlistRequest(
    @NotBlank(message = "Stock symbol is required")
    @Schema(example = "TCS", description = "Stock symbol to add to watchlist")
    String symbol
) {}
