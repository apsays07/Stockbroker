package com.riseup.backend.orders.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.orders.dto.request.PlaceOrderRequest;
import com.riseup.backend.orders.dto.response.*;
import com.riseup.backend.orders.service.OrderService;
import com.riseup.backend.security.model.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PlaceOrderRequest request) {
        OrderResponse response = orderService.placeOrder(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Order placed successfully"));
    }

    @DeleteMapping("/{orderReference}")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("orderReference") String orderReference) {
        OrderResponse response = orderService.cancelOrder(principal.getId(), orderReference);
        return ResponseEntity.ok(ApiResponse.success(response, "Order cancelled successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<OrderHistoryResponse>>> getOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<OrderHistoryResponse> response = orderService.getOrders(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Orders history retrieved successfully"));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<Page<OrderHistoryResponse>>> getPendingOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<OrderHistoryResponse> response = orderService.getPendingOrders(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Pending orders retrieved successfully"));
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<OrderCountResponse>> getOrderCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = orderService.getOrderCount(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new OrderCountResponse(count), "Order count retrieved successfully"));
    }

    @GetMapping("/{orderReference}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByReference(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("orderReference") String orderReference) {
        OrderResponse response = orderService.getOrderByReference(principal.getId(), orderReference);
        return ResponseEntity.ok(ApiResponse.success(response, "Order details retrieved successfully"));
    }
}
