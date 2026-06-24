package com.riseup.backend.dashboard.dto.response;

public record DashboardCountsResponse(
    long holdings,
    long watchlist,
    long trades,
    long orders,
    long pendingOrders
) {}
