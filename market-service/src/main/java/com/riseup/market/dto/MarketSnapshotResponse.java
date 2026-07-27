package com.riseup.market.dto;

public record MarketSnapshotResponse(
    long totalStocks,
    String topGainer,
    String topLoser,
    String highestVolumeStock,
    boolean marketOpen
) {}
