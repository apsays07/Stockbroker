package com.riseup.backend.marketdata.service;

import com.riseup.backend.marketdata.dto.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MarketDataService {
    Page<StockResponse> getAllStocks(Pageable pageable);
    StockResponse getBySymbol(String symbol);
    Page<StockSearchResponse> searchStocks(String query, Pageable pageable);
    List<TopGainerResponse> getTopGainers();
    List<TopLoserResponse> getTopLosers();
    List<VolumeShockerResponse> getVolumeShockers();
    List<String> getAllSectors();
    MarketSnapshotResponse getMarketSnapshot();
    MarketOverviewResponse getMarketOverview();
    Page<StockHistoryResponse> getStockHistory(String symbol, Pageable pageable);
    List<com.riseup.backend.marketdata.domain.Stock> getRawStocks();
}
