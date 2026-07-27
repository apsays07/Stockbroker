package com.riseup.order.consumer;

import com.riseup.backend.kafka.event.*;
import com.riseup.order.entity.Order;
import com.riseup.order.entity.OrderHistory;
import com.riseup.order.entity.OrderStatus;
import com.riseup.order.entity.ProcessedEvent;
import com.riseup.order.repository.OrderHistoryRepository;
import com.riseup.order.repository.OrderRepository;
import com.riseup.order.repository.ProcessedEventRepository;
import com.riseup.order.service.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.cache.CacheManager;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class SagaLifecycleConsumer {

    private final OrderRepository orderRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final OutboxService outboxService;
    private final CacheManager cacheManager;

    @KafkaListener(
            topics = {"notification.events", "orders.events", "trade.events"},
            groupId = "order-service-saga-lifecycle-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        if (!(value instanceof BaseEvent event)) {
            ack.acknowledge();
            return;
        }

        log.info("SagaLifecycleConsumer: received event topic={}, type={}, id={}", 
                record.topic(), event.getEventType(), event.getEventId());

        try {
            // Idempotency check
            if (processedEventRepository.existsById(event.getEventId())) {
                log.info("Duplicate event detected, skipping: {}", event.getEventId());
                ack.acknowledge();
                return;
            }

            if (event instanceof TradeExecutedEvent tradeEvent) {
                handleTradeExecuted(tradeEvent);
            } else if (event instanceof NotificationSentEvent notifEvent) {
                handleNotificationSent(notifEvent);
            } else if (event instanceof SagaFailedEvent failedEvent) {
                handleSagaFailed(failedEvent);
            } else if (event instanceof WalletReservationFailedEvent reserveFailedEvent) {
                handleWalletReservationFailed(reserveFailedEvent);
            }

            // Mark event as processed
            processedEventRepository.save(new ProcessedEvent(event.getEventId(), Instant.now()));

        } catch (Exception e) {
            log.error("Failed to process saga lifecycle event type={}", event.getEventType(), e);
        } finally {
            ack.acknowledge();
        }
    }

    private void handleTradeExecuted(TradeExecutedEvent event) {
        Optional<Order> orderOpt = orderRepository.findById(event.getOrderId());
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.getStatus() == OrderStatus.PENDING) {
                log.info("Updating order Ref={} with execution details: price={}, quantity={}", 
                        order.getOrderReference(), event.getExecutionPrice(), event.getQuantity());
                
                order.setFilledQuantity(event.getQuantity());
                order.setExecutionPrice(event.getExecutionPrice());
                order.setTotalAmount(event.getTotalAmount());
                orderRepository.save(order);
                
                evictOrderCaches(order);
            }
        }
    }

    private void handleNotificationSent(NotificationSentEvent event) {
        // NotificationSentEvent signifies successful end of BUY order saga
        Optional<Order> orderOpt = orderRepository.findById(event.getOrderId());
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.getStatus() == OrderStatus.PENDING) {
                log.info("Saga completed successfully. Transitioning order Ref={} to FILLED", order.getOrderReference());
                
                OrderStatus previousStatus = order.getStatus();
                order.setStatus(OrderStatus.FILLED);
                orderRepository.save(order);

                // Audit History log
                orderHistoryRepository.save(OrderHistory.builder()
                        .order(order)
                        .previousStatus(previousStatus)
                        .newStatus(OrderStatus.FILLED)
                        .reason("Order placement saga completed successfully")
                        .createdAt(Instant.now())
                        .build());

                // Publish generic OrderStatusChangedEvent
                publishStatusChangedEvent(order, previousStatus, OrderStatus.FILLED, "Order Saga completed");
                evictOrderCaches(order);
            }
        }
    }

    private void handleSagaFailed(SagaFailedEvent event) {
        Optional<Order> orderOpt = orderRepository.findById(event.getOrderId());
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.getStatus() == OrderStatus.PENDING) {
                log.info("Saga failed. Transitioning order Ref={} to REJECTED. Reason: {}", 
                        order.getOrderReference(), event.getReason());
                
                OrderStatus previousStatus = order.getStatus();
                order.setStatus(OrderStatus.REJECTED);
                orderRepository.save(order);

                orderHistoryRepository.save(OrderHistory.builder()
                        .order(order)
                        .previousStatus(previousStatus)
                        .newStatus(OrderStatus.REJECTED)
                        .reason(event.getReason())
                        .createdAt(Instant.now())
                        .build());

                publishStatusChangedEvent(order, previousStatus, OrderStatus.REJECTED, event.getReason());
                evictOrderCaches(order);
            }
        }
    }

    private void handleWalletReservationFailed(WalletReservationFailedEvent event) {
        Optional<Order> orderOpt = orderRepository.findById(event.getOrderId());
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.getStatus() == OrderStatus.PENDING) {
                log.info("Wallet reservation failed. Transitioning order Ref={} to REJECTED. Reason: {}", 
                        order.getOrderReference(), event.getReason());
                
                OrderStatus previousStatus = order.getStatus();
                order.setStatus(OrderStatus.REJECTED);
                orderRepository.save(order);

                orderHistoryRepository.save(OrderHistory.builder()
                        .order(order)
                        .previousStatus(previousStatus)
                        .newStatus(OrderStatus.REJECTED)
                        .reason(event.getReason())
                        .createdAt(Instant.now())
                        .build());

                publishStatusChangedEvent(order, previousStatus, OrderStatus.REJECTED, event.getReason());
                evictOrderCaches(order);
            }
        }
    }

    private void publishStatusChangedEvent(Order order, OrderStatus prev, OrderStatus next, String reason) {
        OrderStatusChangedEvent changeEvent = OrderStatusChangedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(order.getId())
                .orderReference(order.getOrderReference())
                .previousStatus(prev.name())
                .newStatus(next.name())
                .statusTimestamp(Instant.now())
                .reason(reason)
                .userId(order.getUser().getId())
                .eventType("order.status.changed")
                .build();
        
        outboxService.saveEvent(changeEvent, "Order", order.getId().toString());
    }

    private void evictOrderCaches(Order order) {
        try {
            org.springframework.cache.Cache ordersCache = cacheManager.getCache("orders");
            if (ordersCache != null) {
                ordersCache.evict(order.getUser().getId());
            }
            org.springframework.cache.Cache openOrdersCache = cacheManager.getCache("open-orders");
            if (openOrdersCache != null) {
                openOrdersCache.evict(order.getUser().getId());
            }
            org.springframework.cache.Cache orderHistoryCache = cacheManager.getCache("order-history");
            if (orderHistoryCache != null) {
                orderHistoryCache.evict(order.getUser().getId());
            }
        } catch (Exception e) {
            log.warn("Cache eviction failed for user {}", order.getUser().getId(), e);
        }
    }
}
