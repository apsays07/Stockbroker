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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Endpoints for managing user stock orders (OMS)")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Place Order", description = "Submits a new market or limit buy/sell order to the system")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Order placed successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Insufficient funds / Invalid quantity or price"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PlaceOrderRequest request) {
        OrderResponse response = orderService.placeOrder(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Order placed successfully"));
    }

    @DeleteMapping("/{orderReference}")
    @Operation(summary = "Cancel Order", description = "Cancels a pending stock order by its reference code")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Order cancelled successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Order cannot be cancelled (e.g. already filled)"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Order reference not found")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("orderReference") String orderReference) {
        OrderResponse response = orderService.cancelOrder(principal.getId(), orderReference);
        return ResponseEntity.ok(ApiResponse.success(response, "Order cancelled successfully"));
    }

    @GetMapping
    @Operation(summary = "Get Orders History", description = "Retrieves a paginated list of all orders submitted by the user")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Orders history successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<Page<OrderHistoryResponse>>> getOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<OrderHistoryResponse> response = orderService.getOrders(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Orders history retrieved successfully"));
    }

    @GetMapping("/pending")
    @Operation(summary = "Get Pending Orders", description = "Retrieves a paginated list of all active pending orders for the user")
    public ResponseEntity<ApiResponse<Page<OrderHistoryResponse>>> getPendingOrders(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<OrderHistoryResponse> response = orderService.getPendingOrders(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Pending orders retrieved successfully"));
    }

    @GetMapping("/count")
    @Operation(summary = "Get User Order Count", description = "Retrieves the total number of orders submitted by the user")
    public ResponseEntity<ApiResponse<OrderCountResponse>> getOrderCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        long count = orderService.getOrderCount(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new OrderCountResponse(count), "Order count retrieved successfully"));
    }

    @GetMapping("/{orderReference}")
    @Operation(summary = "Get Order Details", description = "Retrieves single order details by its reference code")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Order details successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Order reference not found")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByReference(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("orderReference") String orderReference) {
        OrderResponse response = orderService.getOrderByReference(principal.getId(), orderReference);
        return ResponseEntity.ok(ApiResponse.success(response, "Order details retrieved successfully"));
    }
}
