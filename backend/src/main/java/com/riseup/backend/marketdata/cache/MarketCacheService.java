package com.riseup.backend.marketdata.cache;

import com.riseup.backend.marketdata.dto.PriceSnapshotDto;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MarketCacheService {

    public void cachePrice(String symbol, PriceSnapshotDto snapshot) {
        // Caching logic mock
    }

    public Optional<PriceSnapshotDto> getCachedPrice(String symbol) {
        return Optional.empty();
    }
}
