package com.riseup.backend.orders.service;

import com.riseup.backend.orders.dto.request.PlaceOrderRequest;
import com.riseup.backend.orders.dto.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderService {
    OrderResponse placeOrder(UUID userId, PlaceOrderRequest request);
    OrderResponse cancelOrder(UUID userId, String orderReference);
    Page<OrderHistoryResponse> getOrders(UUID userId, Pageable pageable);
    Page<OrderHistoryResponse> getPendingOrders(UUID userId, Pageable pageable);
    OrderResponse getOrderByReference(UUID userId, String orderReference);
    long getOrderCount(UUID userId);
    
    // Scheduler Decoupled Endpoints
    void executePendingOrder(Long orderId);
    void rejectOrder(Long orderId, String reason);
}
