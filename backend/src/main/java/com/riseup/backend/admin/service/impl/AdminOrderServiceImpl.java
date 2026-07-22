package com.riseup.backend.admin.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.admin.dto.AdminOrderResponse;
import com.riseup.backend.admin.service.AdminOrderService;
import com.riseup.backend.admin.specification.OrderSpecifications;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.service.AuditService;
import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.orders.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class AdminOrderServiceImpl implements AdminOrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public AdminOrderServiceImpl(
            OrderRepository orderRepository,
            UserRepository userRepository,
            AuditService auditService,
            ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminOrderResponse> listOrders(
            String status, 
            String symbol, 
            String transactionType, 
            Instant startDate, 
            Instant endDate, 
            Pageable pageable) {
        return orderRepository.findAll(OrderSpecifications.filterOrders(status, symbol, transactionType, startDate, endDate), pageable)
                .map(this::mapToOrderResponse);
    }

    @Override
    public AdminOrderResponse getOrderDetails(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        logAdminAction(adminEmailFromContext(), AuditActionType.ORDER_VIEWED, "ORDER_VIEWED", orderId, "Viewed order lifecycle details");

        return mapToOrderResponse(order);
    }

    private AdminOrderResponse mapToOrderResponse(Order o) {
        return new AdminOrderResponse(
                o.getId(),
                o.getOrderReference(),
                o.getUser().getId(),
                o.getUser().getEmail(),
                o.getStock().getSymbol(),
                o.getOrderType().name(),
                o.getTransactionType().name(),
                o.getQuantity(),
                o.getFilledQuantity(),
                o.getLimitPrice(),
                o.getExecutionPrice(),
                o.getTotalAmount(),
                o.getStatus().name(),
                o.getCreatedAt(),
                o.getUpdatedAt()
        );
    }

    private void logAdminAction(String adminEmail, AuditActionType actionType, String actionName, Long targetOrderId, String reason) {
        try {
            UUID adminId = null;
            if (adminEmail != null && !adminEmail.equals("anonymousUser")) {
                adminId = userRepository.findByEmail(adminEmail).map(User::getId).orElse(null);
            }

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("action", actionName);
            metadata.put("adminId", adminId != null ? adminId.toString() : "SYSTEM");
            metadata.put("targetOrderId", targetOrderId);
            metadata.put("reason", reason);
            metadata.put("timestamp", Instant.now().toString());

            String jsonMetadata = objectMapper.writeValueAsString(metadata);
            auditService.logAction(adminId, actionType, jsonMetadata, "127.0.0.1");
        } catch (Exception e) {
            auditService.logAction(null, actionType, "Action: " + actionName + ", targetOrderId: " + targetOrderId + ", reason: " + reason, "127.0.0.1");
        }
    }

    private String adminEmailFromContext() {
        org.springframework.security.core.Authentication authentication = 
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "admin@riseup.com";
    }
}
