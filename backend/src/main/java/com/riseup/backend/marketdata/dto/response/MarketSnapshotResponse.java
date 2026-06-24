package com.riseup.backend.marketdata.dto.response;

public record MarketSnapshotResponse(
    Long totalStocks,
    String topGainer,
    String topLoser,
    String highestVolume,
    Boolean marketOpen
) {}
