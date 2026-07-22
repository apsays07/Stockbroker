package com.riseup.order.service;

import com.riseup.order.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface OrderService {
    OrderResponse placeOrder(UUID userId, PlaceOrderRequest request);
    OrderResponse cancelOrder(UUID userId, String orderReference);
    OrderResponse modifyOrder(UUID userId, String orderReference, ModifyOrderRequest request);
    OrderResponse getOrderByReference(UUID userId, String orderReference);
    long getOrderCount(UUID userId);
    Page<OrderHistoryResponse> getOrders(UUID userId, Pageable pageable);
    Page<OrderHistoryResponse> getPendingOrders(UUID userId, Pageable pageable);
    Page<OrderHistoryResponse> getCompletedOrders(UUID userId, Pageable pageable);
}
