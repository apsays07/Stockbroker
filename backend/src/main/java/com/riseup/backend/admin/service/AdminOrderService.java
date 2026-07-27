package com.riseup.backend.admin.service;

import com.riseup.backend.admin.dto.AdminOrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.Instant;

public interface AdminOrderService {

    @PreAuthorize("hasRole('ADMIN')")
    Page<AdminOrderResponse> listOrders(
            String status, 
            String symbol, 
            String transactionType, 
            Instant startDate, 
            Instant endDate, 
            Pageable pageable
    );

    @PreAuthorize("hasRole('ADMIN')")
    AdminOrderResponse getOrderDetails(Long orderId);
}
