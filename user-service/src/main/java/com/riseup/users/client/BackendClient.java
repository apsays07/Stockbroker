package com.riseup.users.client;

import com.riseup.users.dto.AdminOrderResponse;
import com.riseup.users.dto.AdminPortfolioResponse;
import com.riseup.users.dto.AdminWalletResponse;
import com.riseup.users.dto.AdminUserActivityResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "backend", contextId = "backendClient")
public interface BackendClient {

    @GetMapping("/api/internal/users/{userId}/wallet")
    AdminWalletResponse getUserWallet(@PathVariable("userId") UUID userId);

    @GetMapping("/api/internal/users/{userId}/portfolio")
    AdminPortfolioResponse getUserPortfolio(@PathVariable("userId") UUID userId);

    @GetMapping("/api/internal/users/{userId}/orders")
    List<AdminOrderResponse> getUserOrders(@PathVariable("userId") UUID userId);

    @GetMapping("/api/internal/users/{userId}/activity")
    AdminUserActivityResponse getUserActivity(@PathVariable("userId") UUID userId);
}
