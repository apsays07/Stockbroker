package com.riseup.order.service;

import com.riseup.order.exception.ResourceConflictException;
import com.riseup.order.exception.ResourceNotFoundException;
import com.riseup.backend.kafka.event.*;
import com.riseup.order.dto.*;
import com.riseup.order.entity.*;
import com.riseup.order.repository.*;
import com.riseup.order.validation.OrderValidationService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final OutboxService outboxService;
    private final OrderValidationService validationService;
    private final CacheManager cacheManager;
    private final RestTemplate restTemplate = new RestTemplate();
    private final Random random = new Random();

    @Value("${app.monolith.url}")
    private String monolithUrl;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Override
    @Transactional
    public OrderResponse placeOrder(UUID userId, PlaceOrderRequest request) {
        log.info("Placing new order: user={}, symbol={}, type={}, direction={}", 
                userId, request.symbol(), request.orderType(), request.transactionType());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Stock stock = stockRepository.findBySymbol(request.symbol().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Stock symbol not found in replica database"));

        // Validate rules
        validationService.validateOrder(userId, stock, request.orderType(), request.transactionType(), request.quantity(), request.limitPrice());

        BigDecimal calculatedTotal = (request.limitPrice() != null ? request.limitPrice() : stock.getCurrentPrice())
                .multiply(BigDecimal.valueOf(request.quantity()));

        String orderReference = generateOrderReference();

        Order order = Order.builder()
                .orderReference(orderReference)
                .user(user)
                .stock(stock)
                .orderType(request.orderType())
                .transactionType(request.transactionType())
                .productType(request.productType())
                .quantity(request.quantity())
                .limitPrice(request.limitPrice())
                .totalAmount(calculatedTotal)
                .status(OrderStatus.PENDING)
                .build();

        Order saved = orderRepository.save(order);

        // Audit History log
        orderHistoryRepository.save(OrderHistory.builder()
                .order(saved)
                .previousStatus(null)
                .newStatus(OrderStatus.PENDING)
                .reason("Order created")
                .createdAt(Instant.now())
                .build());

        evictOrderCaches(userId);

        // Saga/Outbox integrations
        if (request.transactionType() == TransactionType.BUY) {
            // Initiate BUY order Saga in Monolith via Kafka Outbox
            String sagaId = UUID.randomUUID().toString();
            OrderCreatedEvent sagaEvent = OrderCreatedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .sagaId(sagaId)
                    .correlationId(sagaId)
                    .userId(userId)
                    .orderId(saved.getId())
                    .orderReference(orderReference)
                    .symbol(stock.getSymbol())
                    .quantity(saved.getQuantity())
                    .price(saved.getLimitPrice() != null ? saved.getLimitPrice() : stock.getCurrentPrice())
                    .orderType(saved.getOrderType().name())
                    .direction(saved.getTransactionType().name())
                    .totalAmount(saved.getTotalAmount())
                    .eventType("order.created")
                    .build();

            outboxService.saveEvent(sagaEvent, "Order", saved.getId().toString());

        } else {
            // For SELL orders
            if (request.orderType() == OrderType.MARKET) {
                // Execute MARKET SELL synchronously via monolith REST call
                executeMarketSellSynchronously(saved, user.getEmail());
            } else {
                // For LIMIT SELL: save as pending and dispatch Placed event
                publishPlacedEvent(saved);
            }
        }

        return mapToResponse(saved);
    }

    private void executeMarketSellSynchronously(Order order, String email) {
        try {
            String jwtToken = generateSystemJwt(email);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(jwtToken);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("symbol", order.getStock().getSymbol());
            requestBody.put("quantity", order.getQuantity());

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            String url = monolithUrl + "/api/trades/sell";

            ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(url, entity, (Class<Map<String, Object>>) (Class<?>) Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                Map<String, Object> data = (Map<String, Object>) body.get("data");

                BigDecimal execPrice = new BigDecimal(data.get("executionPrice").toString());
                BigDecimal totalAmount = new BigDecimal(data.get("totalAmount").toString());

                order.setStatus(OrderStatus.FILLED);
                order.setFilledQuantity(order.getQuantity());
                order.setExecutionPrice(execPrice);
                order.setTotalAmount(totalAmount);
                orderRepository.save(order);

                orderHistoryRepository.save(OrderHistory.builder()
                        .order(order)
                        .previousStatus(OrderStatus.PENDING)
                        .newStatus(OrderStatus.FILLED)
                        .reason("Market Sell executed synchronously")
                        .createdAt(Instant.now())
                        .build());

                // Publish execution & generic state change event
                publishExecutedEvent(order);
                log.info("Market Sell executed successfully for order Ref={}", order.getOrderReference());
            } else {
                throw new RuntimeException("Monolith sell execution returned status: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("Sync Market Sell execution failed for Ref={}. Rejecting order.", order.getOrderReference(), e);
            order.setStatus(OrderStatus.REJECTED);
            orderRepository.save(order);

            orderHistoryRepository.save(OrderHistory.builder()
                    .order(order)
                    .previousStatus(OrderStatus.PENDING)
                    .newStatus(OrderStatus.REJECTED)
                    .reason("Market Sell execution failed: " + e.getMessage())
                    .createdAt(Instant.now())
                    .build());

            publishRejectedEvent(order, e.getMessage());
        }
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(UUID userId, String orderReference) {
        log.info("Cancelling order Ref={} for user={}", orderReference, userId);

        Order order = orderRepository.findByOrderReferenceAndUser_Id(orderReference, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found or access denied"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResourceConflictException("Order cannot be cancelled in status: " + order.getStatus());
        }

        try {
            OrderStatus previousStatus = order.getStatus();
            order.setStatus(OrderStatus.CANCELLED);
            Order saved = orderRepository.save(order);

            orderHistoryRepository.save(OrderHistory.builder()
                    .order(saved)
                    .previousStatus(previousStatus)
                    .newStatus(OrderStatus.CANCELLED)
                    .reason("User cancelled the order")
                    .createdAt(Instant.now())
                    .build());

            evictOrderCaches(userId);

            // Publish Cancelled Event
            OrderCancelledEvent cancelledEvent = OrderCancelledEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(saved.getId())
                    .orderReference(orderReference)
                    .symbol(saved.getStock().getSymbol())
                    .reason("User cancellation request")
                    .userId(userId)
                    .eventType("order.cancelled")
                    .build();

            outboxService.saveEvent(cancelledEvent, "Order", saved.getId().toString());
            publishStatusChangedEvent(saved, previousStatus, OrderStatus.CANCELLED, "Cancelled by user");

            return mapToResponse(saved);

        } catch (ObjectOptimisticLockingFailureException ex) {
            log.warn("Optimistic locking conflict on cancel of order Ref={}", orderReference);
            throw new ResourceConflictException("This order is currently being executed or modified by another transaction.");
        }
    }

    @Override
    @Transactional
    public OrderResponse modifyOrder(UUID userId, String orderReference, ModifyOrderRequest request) {
        log.info("Modifying order Ref={} for user={}", orderReference, userId);

        Order order = orderRepository.findByOrderReferenceAndUser_Id(orderReference, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found or access denied"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResourceConflictException("Order cannot be modified in status: " + order.getStatus());
        }

        try {
            // Cancel original order first
            OrderStatus previousStatus = order.getStatus();
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);

            orderHistoryRepository.save(OrderHistory.builder()
                    .order(order)
                    .previousStatus(previousStatus)
                    .newStatus(OrderStatus.CANCELLED)
                    .reason("Order cancelled due to modification request")
                    .createdAt(Instant.now())
                    .build());

            // Publish cancellation to release old funds/holdings
            OrderCancelledEvent cancelledEvent = OrderCancelledEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(order.getId())
                    .orderReference(orderReference)
                    .symbol(order.getStock().getSymbol())
                    .reason("Modification cancellation")
                    .userId(userId)
                    .eventType("order.cancelled")
                    .build();
            outboxService.saveEvent(cancelledEvent, "Order", order.getId().toString());
            publishStatusChangedEvent(order, previousStatus, OrderStatus.CANCELLED, "Cancelled due to modification");

            // Build new PlaceOrderRequest with modified properties
            PlaceOrderRequest newRequest = new PlaceOrderRequest(
                    order.getStock().getSymbol(),
                    order.getOrderType(),
                    order.getTransactionType(),
                    request.productType() != null ? request.productType() : order.getProductType(),
                    request.quantity() != null ? request.quantity() : order.getQuantity(),
                    request.limitPrice() != null ? request.limitPrice() : order.getLimitPrice()
            );

            log.info("Submitting replacement order for Ref={}", orderReference);
            return placeOrder(userId, newRequest);

        } catch (ObjectOptimisticLockingFailureException ex) {
            log.warn("Optimistic locking conflict on modification of order Ref={}", orderReference);
            throw new ResourceConflictException("This order is currently being executed or cancelled by another transaction.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "orders", key = "#orderReference")
    public OrderResponse getOrderByReference(UUID userId, String orderReference) {
        Order order = orderRepository.findByOrderReferenceAndUser_Id(orderReference, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found or access denied"));
        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public long getOrderCount(UUID userId) {
        return orderRepository.countByUser_Id(userId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "order-history", key = "#userId + '_' + #pageable.pageNumber")
    public Page<OrderHistoryResponse> getOrders(UUID userId, Pageable pageable) {
        return orderRepository.findByUser_IdOrderByCreatedAtDesc(userId, pageable)
                .map(this::mapToHistoryResponse);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "open-orders", key = "#userId + '_' + #pageable.pageNumber")
    public Page<OrderHistoryResponse> getPendingOrders(UUID userId, Pageable pageable) {
        return orderRepository.findByUser_IdAndStatusOrderByCreatedAtDesc(userId, OrderStatus.PENDING, pageable)
                .map(this::mapToHistoryResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderHistoryResponse> getCompletedOrders(UUID userId, Pageable pageable) {
        return orderRepository.findByUser_IdAndStatusOrderByCreatedAtDesc(userId, OrderStatus.FILLED, pageable)
                .map(this::mapToHistoryResponse);
    }

    private void publishPlacedEvent(Order order) {
        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(order.getId())
                .orderReference(order.getOrderReference())
                .symbol(order.getStock().getSymbol())
                .orderType(order.getOrderType().name())
                .direction(order.getTransactionType().name())
                .quantity(order.getQuantity())
                .price(order.getLimitPrice())
                .status(order.getStatus().name())
                .userId(order.getUser().getId())
                .eventType("order.placed")
                .build();
        outboxService.saveEvent(event, "Order", order.getId().toString());
        publishStatusChangedEvent(order, null, OrderStatus.PENDING, "Order placed");
    }

    private void publishExecutedEvent(Order order) {
        OrderExecutedEvent event = OrderExecutedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(order.getId())
                .orderReference(order.getOrderReference())
                .symbol(order.getStock().getSymbol())
                .direction(order.getTransactionType().name())
                .quantity(order.getQuantity())
                .executionPrice(order.getExecutionPrice())
                .totalValue(order.getTotalAmount())
                .status(order.getStatus().name())
                .userId(order.getUser().getId())
                .eventType("order.executed")
                .build();
        outboxService.saveEvent(event, "Order", order.getId().toString());
        publishStatusChangedEvent(order, OrderStatus.PENDING, OrderStatus.FILLED, "Order executed successfully");
    }

    private void publishRejectedEvent(Order order, String reason) {
        SagaFailedEvent event = SagaFailedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(order.getId())
                .orderReference(order.getOrderReference())
                .reason(reason)
                .userId(order.getUser().getId())
                .eventType("order.saga.failed")
                .build();
        outboxService.saveEvent(event, "Order", order.getId().toString());
        publishStatusChangedEvent(order, OrderStatus.PENDING, OrderStatus.REJECTED, reason);
    }

    private void publishStatusChangedEvent(Order order, OrderStatus prev, OrderStatus next, String reason) {
        OrderStatusChangedEvent changeEvent = OrderStatusChangedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(order.getId())
                .orderReference(order.getOrderReference())
                .previousStatus(prev != null ? prev.name() : "NULL")
                .newStatus(next.name())
                .statusTimestamp(Instant.now())
                .reason(reason)
                .userId(order.getUser().getId())
                .eventType("order.status.changed")
                .build();
        
        outboxService.saveEvent(changeEvent, "Order", order.getId().toString());
    }

    private void evictOrderCaches(UUID userId) {
        try {
            org.springframework.cache.Cache ordersCache = cacheManager.getCache("orders");
            if (ordersCache != null) {
                ordersCache.clear(); // Clear all user keys since pagination page numbers vary
            }
            org.springframework.cache.Cache openOrdersCache = cacheManager.getCache("open-orders");
            if (openOrdersCache != null) {
                openOrdersCache.clear();
            }
            org.springframework.cache.Cache orderHistoryCache = cacheManager.getCache("order-history");
            if (orderHistoryCache != null) {
                orderHistoryCache.clear();
            }
        } catch (Exception e) {
            log.warn("Cache eviction failed for user {}", userId, e);
        }
    }

    private String generateOrderReference() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomNum = 10000 + random.nextInt(90000);
        return String.format("ORD-%s-%d", dateStr, randomNum);
    }

    private String generateSystemJwt(String email) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private OrderResponse mapToResponse(Order o) {
        return new OrderResponse(
                o.getId(),
                o.getOrderReference(),
                o.getStock().getSymbol(),
                o.getOrderType(),
                o.getTransactionType(),
                o.getProductType(),
                o.getQuantity(),
                o.getFilledQuantity(),
                o.getQuantity() - o.getFilledQuantity(),
                o.getLimitPrice(),
                o.getExecutionPrice(),
                o.getStatus(),
                o.getCreatedAt()
        );
    }

    private OrderHistoryResponse mapToHistoryResponse(Order o) {
        return new OrderHistoryResponse(
                o.getId(),
                o.getOrderReference(),
                o.getStock().getSymbol(),
                o.getOrderType(),
                o.getTransactionType(),
                o.getQuantity(),
                o.getFilledQuantity(),
                o.getQuantity() - o.getFilledQuantity(),
                o.getStatus(),
                o.getCreatedAt()
        );
    }
}
