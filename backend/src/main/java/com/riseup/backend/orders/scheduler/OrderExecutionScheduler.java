package com.riseup.backend.orders.scheduler;

import com.riseup.backend.core.constants.enums.*;
import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.orders.repository.OrderRepository;
import com.riseup.backend.orders.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class OrderExecutionScheduler {

    private static final Logger log = LoggerFactory.getLogger(OrderExecutionScheduler.class);

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderExecutionScheduler(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @Scheduled(fixedRate = 10000)
    public void processLimitOrders() {
        log.debug("Checking pending limit orders...");
        int pageSize = 100;
        Long lastId = 0L;
        List<Order> pendingOrders;

        int processedOrders = 0;
        int executedOrders = 0;
        int rejectedOrders = 0;

        do {
            Pageable pageable = PageRequest.of(0, pageSize);
            pendingOrders = orderRepository.findByStatusAndIdGreaterThanOrderByIdAsc(OrderStatus.PENDING, lastId, pageable);
            
            for (Order order : pendingOrders) {
                lastId = order.getId();
                processedOrders++;

                if (order.getOrderType() != OrderType.LIMIT) {
                    continue;
                }

                // Check active status
                if (!order.getStock().getIsActive()) {
                    continue;
                }

                // Check market status
                if (order.getStock().getMarketStatus() != MarketStatus.OPEN) {
                    continue;
                }

                BigDecimal currentPrice = order.getStock().getCurrentPrice();
                BigDecimal limitPrice = order.getLimitPrice();
                boolean match = false;

                if (order.getTransactionType() == TransactionType.BUY && currentPrice.compareTo(limitPrice) <= 0) {
                    match = true;
                } else if (order.getTransactionType() == TransactionType.SELL && currentPrice.compareTo(limitPrice) >= 0) {
                    match = true;
                }

                if (match) {
                    log.info("Matching limit order found: Ref={}, currentPrice={}, limitPrice={}", order.getOrderReference(), currentPrice, limitPrice);
                    try {
                        orderService.executePendingOrder(order.getId());
                        executedOrders++;
                    } catch (Exception e) {
                        log.error("Failed to execute limit order reference={}. Attempting rejection.", order.getOrderReference(), e);
                        try {
                            orderService.rejectOrder(order.getId(), e.getMessage());
                            rejectedOrders++;
                        } catch (Exception ex) {
                            log.error("Failed to reject limit order reference={}", order.getOrderReference(), ex);
                        }
                    }
                }
            }
        } while (!pendingOrders.isEmpty());

        if (processedOrders > 0) {
            log.info("Limit order batch execution finished: processed={}, executed={}, rejected={}", 
                    processedOrders, executedOrders, rejectedOrders);
        }
    }
}
