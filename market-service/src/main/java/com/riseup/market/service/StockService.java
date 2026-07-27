package com.riseup.market.service;

import com.riseup.market.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StockService {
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
}
