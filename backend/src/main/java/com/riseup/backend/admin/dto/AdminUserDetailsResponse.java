package com.riseup.backend.admin.dto;

import java.util.List;

public record AdminUserDetailsResponse(
    AdminUserResponse user,
    AdminWalletResponse wallet,
    AdminPortfolioResponse portfolioSummary,
    List<AdminOrderResponse> recentOrders
) {}
