package com.riseup.users.dto;

import java.util.List;

public record AdminUserDetailsResponse(
    AdminUserResponse user,
    AdminWalletResponse wallet,
    AdminPortfolioResponse portfolioSummary,
    List<AdminOrderResponse> recentOrders
) {}
