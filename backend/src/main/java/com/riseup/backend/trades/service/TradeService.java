package com.riseup.backend.trades.service;

import com.riseup.backend.trades.dto.request.BuyStockRequest;
import com.riseup.backend.trades.dto.request.SellStockRequest;
import com.riseup.backend.trades.dto.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface TradeService {
    TradeResponse buyStock(UUID userId, BuyStockRequest request);
    TradeResponse sellStock(UUID userId, SellStockRequest request);
    Page<TradeHistoryResponse> getTradeHistory(UUID userId, Pageable pageable);
    TradeSummaryResponse getTradeSummary(UUID userId);
    long getTradeCount(UUID userId);
    TradeResponse executeTradeForOrder(UUID userId, Long orderId, String orderReference, String symbol, int quantity, com.riseup.backend.core.constants.enums.TradeType tradeType);
    void cancelTradeForOrder(UUID userId, Long orderId);
}
