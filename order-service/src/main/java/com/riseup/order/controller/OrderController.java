package com.riseup.order.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.order.dto.*;
import com.riseup.order.security.UserPrincipal;
import com.riseup.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders Management", description = "Endpoints for placing, modifying, cancelling and tracking stock orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Place Order", description = "Submits a new market or limit buy/sell order")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Order placed successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request parameters / Insufficient balance"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PlaceOrderRequest request) {
        OrderResponse response = orderService.placeOrder(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Order placed successfully"));
    }

    @DeleteMapping("/{orderReference}")
    @Operation(summary = "Cancel Order", description = "Cancels a pending stock order by reference")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String orderReference) {
        OrderResponse response = orderService.cancelOrder(principal.getId(), orderReference);
        return ResponseEntity.ok(ApiResponse.success(response, "Order cancelled successfully"));
    }

    @PutMapping("/{orderReference}")
    @Operation(summary = "Modify Order", description = "Modifies a pending stock order by reference (cancels and places new order)")
    public ResponseEntity<ApiResponse<OrderResponse>> modifyOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String orderReference,
            @Valid @RequestBody ModifyOrderRequest request) {
        OrderResponse response = orderService.modifyOrder(principal.getId(), orderReference, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Order modified successfully"));
    }

    @GetMapping("/{orderReference}")
    @Operation(summary = "Get Order Details", description = "Retrieves order details by reference")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByReference(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String orderReference) {
        OrderResponse response = orderService.getOrderByReference(principal.getId(), orderReference);
        return ResponseEntity.ok(ApiResponse.success(response, "Order details retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get Orders History", description = "Retrieves paginated orders history for the user")
    public ResponseEntity<ApiResponse<Page<OrderHistoryResponse>>> getOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<OrderHistoryResponse> response = orderService.getOrders(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Orders history retrieved successfully"));
    }

    @GetMapping("/pending")
    @Operation(summary = "Get Pending Orders", description = "Retrieves paginated pending orders for the user")
    public ResponseEntity<ApiResponse<Page<OrderHistoryResponse>>> getPendingOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<OrderHistoryResponse> response = orderService.getPendingOrders(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Pending orders retrieved successfully"));
    }

    @GetMapping("/completed")
    @Operation(summary = "Get Completed Orders", description = "Retrieves paginated filled orders for the user")
    public ResponseEntity<ApiResponse<Page<OrderHistoryResponse>>> getCompletedOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<OrderHistoryResponse> response = orderService.getCompletedOrders(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Completed orders retrieved successfully"));
    }

    @GetMapping("/count")
    @Operation(summary = "Get User Order Count", description = "Retrieves total count of user orders")
    public ResponseEntity<ApiResponse<OrderCountResponse>> getOrderCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = orderService.getOrderCount(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new OrderCountResponse(count), "Order count retrieved successfully"));
    }
}
