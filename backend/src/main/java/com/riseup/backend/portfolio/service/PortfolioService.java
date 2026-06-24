package com.riseup.backend.portfolio.service;

import com.riseup.backend.portfolio.dto.response.HoldingResponse;
import com.riseup.backend.portfolio.dto.response.PortfolioSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.UUID;

public interface PortfolioService {

    Page<HoldingResponse> getPortfolio(UUID userId, Pageable pageable);

    HoldingResponse getHolding(UUID userId, String symbol);

    PortfolioSummaryResponse getSummary(UUID userId);

    long getHoldingCount(UUID userId);

    void addHolding(UUID userId, String symbol, int quantity, BigDecimal buyPrice);

    void removeHolding(UUID userId, String symbol, int quantity);
}
