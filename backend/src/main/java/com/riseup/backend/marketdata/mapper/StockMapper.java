package com.riseup.backend.marketdata.mapper;

import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.domain.StockPriceHistory;
import com.riseup.backend.marketdata.dto.response.StockHistoryResponse;
import com.riseup.backend.marketdata.dto.response.StockResponse;
import com.riseup.backend.marketdata.dto.response.StockSearchResponse;
import com.riseup.backend.marketdata.dto.response.TopGainerResponse;
import com.riseup.backend.marketdata.dto.response.TopLoserResponse;
import com.riseup.backend.marketdata.dto.response.VolumeShockerResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class StockMapper {

    public static StockResponse toStockResponse(Stock stock) {
        if (stock == null) return null;
        return new StockResponse(
            stock.getSymbol(),
            stock.getCompanyName(),
            stock.getSector(),
            stock.getCurrentPrice(),
            stock.getDayHigh(),
            stock.getDayLow(),
            stock.getVolume(),
            stock.getMarketCap(),
            stock.getMarketStatus() != null ? stock.getMarketStatus().name() : null
        );
    }

    public static StockSearchResponse toStockSearchResponse(Stock stock) {
        if (stock == null) return null;
        return new StockSearchResponse(
            stock.getSymbol(),
            stock.getCompanyName(),
            stock.getCurrentPrice()
        );
    }

    public static TopGainerResponse toTopGainerResponse(Stock stock) {
        if (stock == null) return null;
        BigDecimal change = calculatePercentChange(stock);
        return new TopGainerResponse(
            stock.getSymbol(),
            stock.getCompanyName(),
            stock.getCurrentPrice(),
            stock.getPreviousClose(),
            change
        );
    }

    public static TopLoserResponse toTopLoserResponse(Stock stock) {
        if (stock == null) return null;
        BigDecimal change = calculatePercentChange(stock);
        return new TopLoserResponse(
            stock.getSymbol(),
            stock.getCompanyName(),
            stock.getCurrentPrice(),
            stock.getPreviousClose(),
            change
        );
    }

    public static VolumeShockerResponse toVolumeShockerResponse(Stock stock) {
        if (stock == null) return null;
        return new VolumeShockerResponse(
            stock.getSymbol(),
            stock.getCompanyName(),
            stock.getCurrentPrice(),
            stock.getVolume()
        );
    }

    public static StockHistoryResponse toStockHistoryResponse(StockPriceHistory history) {
        if (history == null) return null;
        return new StockHistoryResponse(
            history.getOpenPrice(),
            history.getHighPrice(),
            history.getLowPrice(),
            history.getClosePrice(),
            history.getVolume(),
            history.getRecordedAt()
        );
    }

    private static BigDecimal calculatePercentChange(Stock stock) {
        BigDecimal current = stock.getCurrentPrice();
        BigDecimal prev = stock.getPreviousClose();
        if (prev == null || prev.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return current.subtract(prev)
            .divide(prev, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100))
            .setScale(2, RoundingMode.HALF_UP);
    }
}
