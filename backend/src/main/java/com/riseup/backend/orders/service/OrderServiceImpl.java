package com.riseup.backend.orders.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.audit.annotation.Audit;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.core.constants.enums.*;
import com.riseup.backend.core.exception.ResourceConflictException;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.repository.StockRepository;
import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.orders.dto.request.PlaceOrderRequest;
import com.riseup.backend.orders.dto.response.*;
import com.riseup.backend.orders.repository.OrderRepository;
import com.riseup.backend.portfolio.domain.Holding;
import com.riseup.backend.portfolio.repository.HoldingRepository;
import com.riseup.backend.wallet.domain.Wallet;
import com.riseup.backend.wallet.repository.WalletRepository;
import com.riseup.backend.wallet.service.WalletService;
import com.riseup.backend.trades.service.TradeService;
import com.riseup.backend.trades.dto.request.BuyStockRequest;
import com.riseup.backend.trades.dto.request.SellStockRequest;
import com.riseup.backend.trades.dto.response.TradeResponse;
import com.riseup.backend.notifications.service.NotificationService;
import com.riseup.backend.email.service.EmailPublisher;
import org.springframework.cache.CacheManager;
import com.riseup.backend.kafka.service.KafkaEventPublisher;
import com.riseup.backend.kafka.event.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.micrometer.observation.annotation.Observed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.UUID;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final HoldingRepository holdingRepository;
    private final WalletRepository walletRepository;
    private final WalletService walletService;
    private final TradeService tradeService;
    private final NotificationService notificationService;
    private final CacheManager cacheManager;
    private final EmailPublisher emailPublisher;
    private final KafkaEventPublisher kafkaEventPublisher;
    private final com.riseup.backend.saga.service.OrderSagaManager sagaManager;
    private final com.riseup.backend.saga.repository.SagaInstanceRepository sagaInstanceRepository;
    private final Random random = new Random();

    public OrderServiceImpl(
            OrderRepository orderRepository,
            UserRepository userRepository,
            StockRepository stockRepository,
            HoldingRepository holdingRepository,
            WalletRepository walletRepository,
            WalletService walletService,
            TradeService tradeService,
            NotificationService notificationService,
            CacheManager cacheManager,
            EmailPublisher emailPublisher,
            KafkaEventPublisher kafkaEventPublisher,
            com.riseup.backend.saga.service.OrderSagaManager sagaManager,
            com.riseup.backend.saga.repository.SagaInstanceRepository sagaInstanceRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.holdingRepository = holdingRepository;
        this.walletRepository = walletRepository;
        this.walletService = walletService;
        this.tradeService = tradeService;
        this.notificationService = notificationService;
        this.cacheManager = cacheManager;
        this.emailPublisher = emailPublisher;
        this.kafkaEventPublisher = kafkaEventPublisher;
        this.sagaManager = sagaManager;
        this.sagaInstanceRepository = sagaInstanceRepository;
    }

    @Override
    @Audit(action = AuditActionType.ORDER_PLACED, entity = "ORDER", description = "Stock order placed")
    @Observed(name = "order.place")
    public OrderResponse placeOrder(UUID userId, PlaceOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Stock stock = stockRepository.findBySymbol(request.symbol())
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));

        if (!stock.getIsActive()) {
            throw new ResourceConflictException("Stock is currently unavailable for trading");
        }
        if (stock.getMarketStatus() != MarketStatus.OPEN) {
            throw new ResourceConflictException("Market is currently closed");
        }

        // Limit Order validations
        if (request.orderType() == OrderType.LIMIT) {
            if (request.limitPrice() == null || request.limitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Limit price must be greater than zero for LIMIT orders");
            }
        } else {
            if (request.limitPrice() != null) {
                throw new IllegalArgumentException("Limit price must be null for MARKET orders");
            }
        }

        // Generate unique order reference loop
        String ref;
        do {
            ref = generateOrderReferenceRaw();
        } while (orderRepository.findByOrderReference(ref).isPresent());

        Order order = Order.builder()
                .orderReference(ref)
                .user(user)
                .stock(stock)
                .orderType(request.orderType())
                .transactionType(request.transactionType())
                .quantity(request.quantity())
                .status(OrderStatus.PENDING)
                .build();

        if (request.orderType() == OrderType.LIMIT) {
            order.setLimitPrice(request.limitPrice());
            order.setTotalAmount(request.limitPrice().multiply(BigDecimal.valueOf(request.quantity())));
        } else {
            order.setTotalAmount(stock.getCurrentPrice().multiply(BigDecimal.valueOf(request.quantity())));
        }

        if (request.transactionType() == TransactionType.BUY) {
            // For BUY orders, fund reservation is performed asynchronously by the WalletConsumer in the Saga
        } else {
            Holding holding = holdingRepository.findByUser_IdAndStock_Id(userId, stock.getId())
                    .orElseThrow(() -> new ResourceConflictException("Holding not found"));
            int pendingSellQty = orderRepository.getPendingQuantitySum(userId, stock.getId(), TransactionType.SELL);
            if (holding.getQuantity() - pendingSellQty < request.quantity()) {
                throw new ResourceConflictException("Insufficient holding quantity available for sale");
            }
        }

        Order saved = orderRepository.save(order);

        if (request.transactionType() == TransactionType.BUY) {
            String sagaId = UUID.randomUUID().toString();
            sagaManager.createSaga(sagaId, saved.getId(), userId, com.riseup.backend.saga.domain.SagaType.ORDER);

            sagaManager.publishNextEvent(com.riseup.backend.kafka.event.OrderCreatedEvent.builder()
                    .sagaId(sagaId)
                    .correlationId(sagaId)
                    .userId(userId)
                    .orderId(saved.getId())
                    .orderReference(saved.getOrderReference())
                    .symbol(saved.getStock().getSymbol())
                    .quantity(saved.getQuantity())
                    .price(saved.getLimitPrice() != null ? saved.getLimitPrice() : saved.getStock().getCurrentPrice())
                    .orderType(saved.getOrderType().name())
                    .direction(saved.getTransactionType().name())
                    .totalAmount(saved.getTotalAmount())
                    .eventType("order.created")
                    .build());
        }
        
        String action = request.transactionType() == TransactionType.BUY ? "buy" : "sell";
        notificationService.createNotification(
                userId, 
                "Order Placed", 
                String.format("Placed order to %s %d shares of %s", action, request.quantity(), stock.getSymbol()), 
                NotificationType.ORDER_PLACED
        );

        // Programmatically evict dashboard count caches
        evictDashboardCache(userId);

        kafkaEventPublisher.publish(OrderPlacedEvent.builder()
                .userId(userId)
                .eventType("order.placed")
                .orderId(saved.getId())
                .orderReference(saved.getOrderReference())
                .symbol(saved.getStock().getSymbol())
                .orderType(saved.getOrderType().name())
                .direction(saved.getTransactionType().name())
                .quantity(saved.getQuantity())
                .price(saved.getLimitPrice() != null ? saved.getLimitPrice() : saved.getStock().getCurrentPrice())
                .status(saved.getStatus().name())
                .build());

        // Immediate execution for MARKET SELL orders (MARKET BUY orders are asynchronous)
        if (saved.getOrderType() == OrderType.MARKET && saved.getTransactionType() == TransactionType.SELL) {
            executePendingOrder(saved.getId());
        }

        return mapToResponse(saved);
    }

    @Override
    @Audit(action = AuditActionType.ORDER_CANCELLED, entity = "ORDER", description = "Stock order cancelled")
    public OrderResponse cancelOrder(UUID userId, String orderReference) {
        Order order = orderRepository.findByOrderReferenceAndUser_Id(orderReference, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found or access denied"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResourceConflictException("Only PENDING orders can be cancelled");
        }

        if (order.getTransactionType() == TransactionType.BUY) {
            walletService.releaseFunds(userId, order.getTotalAmount(), orderReference);
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);

        emailPublisher.publishOrderCancelledEmail(order.getUser(), saved);

        String action = order.getTransactionType() == TransactionType.BUY ? "buy" : "sell";
        notificationService.createNotification(
                userId, 
                "Order Cancelled", 
                String.format("Order to %s %d shares of %s cancelled", action, order.getQuantity(), order.getStock().getSymbol()), 
                NotificationType.ORDER_CANCELLED
        );

        evictDashboardCache(userId);

        kafkaEventPublisher.publish(OrderCancelledEvent.builder()
                .userId(userId)
                .eventType("order.cancelled")
                .orderId(saved.getId())
                .orderReference(saved.getOrderReference())
                .symbol(saved.getStock().getSymbol())
                .build());

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderHistoryResponse> getOrders(UUID userId, Pageable pageable) {
        return orderRepository.findByUser_IdOrderByCreatedAtDesc(userId, pageable)
                .map(o -> new OrderHistoryResponse(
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
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderHistoryResponse> getPendingOrders(UUID userId, Pageable pageable) {
        return orderRepository.findByUser_IdAndStatusOrderByCreatedAtDesc(userId, OrderStatus.PENDING, pageable)
                .map(o -> new OrderHistoryResponse(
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
                ));
    }

    @Override
    @Transactional(readOnly = true)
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
    @Transactional
    public void executePendingOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            return; // Order already processed or cancelled
        }

        if (order.getTransactionType() == TransactionType.BUY) {
            java.util.Optional<com.riseup.backend.saga.domain.SagaInstance> sagaOpt = sagaInstanceRepository.findByOrderId(orderId);
            if (sagaOpt.isPresent()) {
                com.riseup.backend.saga.domain.SagaInstance saga = sagaOpt.get();
                sagaManager.publishNextEvent(com.riseup.backend.kafka.event.WalletReservedEvent.builder()
                        .sagaId(saga.getSagaId())
                        .correlationId(saga.getSagaId())
                        .userId(order.getUser().getId())
                        .orderId(order.getId())
                        .orderReference(order.getOrderReference())
                        .amount(order.getTotalAmount())
                        .matched(true)
                        .eventType("wallet.reserved")
                        .build());
                return;
            }

            // Fallback for legacy / non-saga orders
            // Price revalidation performed BEFORE releasing funds to completely avoid double-release
            BigDecimal actualTotal = order.getStock().getCurrentPrice().multiply(BigDecimal.valueOf(order.getQuantity()));
            Wallet wallet = walletRepository.findByUserId(order.getUser().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

            BigDecimal capacity = wallet.getAvailableBalance().add(order.getTotalAmount());
            if (capacity.compareTo(actualTotal) < 0) {
                throw new ResourceConflictException("Order rejected due to price increase beyond reserved amount");
            }

            // Safe release: only happens after validation succeeds
            walletService.releaseFunds(order.getUser().getId(), order.getTotalAmount(), order.getOrderReference());

            TradeResponse trade = tradeService.buyStock(
                    order.getUser().getId(), 
                    new BuyStockRequest(order.getStock().getSymbol(), order.getQuantity())
            );
            order.setStatus(OrderStatus.FILLED);
            order.setFilledQuantity(order.getQuantity());
            order.setExecutionPrice(trade.executionPrice());
            order.setTotalAmount(trade.totalAmount());
        } else {
            TradeResponse trade = tradeService.sellStock(
                    order.getUser().getId(), 
                    new SellStockRequest(order.getStock().getSymbol(), order.getQuantity())
            );
            order.setStatus(OrderStatus.FILLED);
            order.setFilledQuantity(order.getQuantity());
            order.setExecutionPrice(trade.executionPrice());
            order.setTotalAmount(trade.totalAmount());
        }

        orderRepository.save(order);

        emailPublisher.publishOrderConfirmationEmail(order.getUser(), order);

        String action = order.getTransactionType() == TransactionType.BUY ? "buy" : "sell";
        notificationService.createNotification(
                order.getUser().getId(), 
                "Order Executed", 
                String.format("%s %d shares of %s", action, order.getQuantity(), order.getStock().getSymbol()), 
                NotificationType.ORDER_EXECUTED
        );

        evictDashboardCache(order.getUser().getId());

        kafkaEventPublisher.publish(OrderExecutedEvent.builder()
                .userId(order.getUser().getId())
                .eventType("order.executed")
                .orderId(order.getId())
                .orderReference(order.getOrderReference())
                .symbol(order.getStock().getSymbol())
                .direction(order.getTransactionType().name())
                .quantity(order.getQuantity())
                .executionPrice(order.getExecutionPrice())
                .totalValue(order.getTotalAmount())
                .status(order.getStatus().name())
                .build());
    }

    @Override
    @Transactional
    public void rejectOrder(Long orderId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            return;
        }

        if (order.getTransactionType() == TransactionType.BUY) {
            // Release blocked funds back to user wallet
            walletService.releaseFunds(order.getUser().getId(), order.getTotalAmount(), order.getOrderReference());
        }

        order.setStatus(OrderStatus.REJECTED);
        orderRepository.save(order);

        String action = order.getTransactionType() == TransactionType.BUY ? "buy" : "sell";
        notificationService.createNotification(
                order.getUser().getId(), 
                "Order Rejected", 
                String.format("Order to %s %d shares of %s rejected: %s", action, order.getQuantity(), order.getStock().getSymbol(), reason), 
                NotificationType.ORDER_REJECTED
        );

        evictDashboardCache(order.getUser().getId());
    }

    private void evictDashboardCache(UUID userId) {
        try {
            org.springframework.cache.Cache cache = cacheManager.getCache("dashboard-summary");
            if (cache != null) {
                cache.evict(userId);
            }
        } catch (Exception e) {
            // Log warning, do not crash execution
        }
    }

    private String generateOrderReferenceRaw() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomNum = 10000 + random.nextInt(90000);
        return String.format("ORD-%s-%d", dateStr, randomNum);
    }

    private OrderResponse mapToResponse(Order o) {
        return new OrderResponse(
                o.getId(),
                o.getOrderReference(),
                o.getStock().getSymbol(),
                o.getOrderType(),
                o.getTransactionType(),
                o.getQuantity(),
                o.getFilledQuantity(),
                o.getQuantity() - o.getFilledQuantity(),
                o.getLimitPrice(),
                o.getExecutionPrice(),
                o.getStatus(),
                o.getCreatedAt()
        );
    }
}
