package com.riseup.backend.dashboard.service;

import com.riseup.backend.dashboard.dto.response.*;
import java.util.List;
import java.util.UUID;

public interface DashboardService {
    DashboardSummaryResponse getDashboardSummary(UUID userId);
    DashboardCountsResponse getDashboardCounts(UUID userId);
    List<PortfolioPerformanceResponse> getPortfolioPerformance(UUID userId);
    List<SectorAllocationResponse> getSectorAllocation(UUID userId);
    List<TopPerformerResponse> getTopPerformers(UUID userId);
    List<TopPerformerResponse> getTopLosers(UUID userId);
    TradeAnalyticsResponse getTradeAnalytics(UUID userId);
}
