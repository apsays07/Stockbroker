package com.riseup.backend.kafka.consumer;

import com.riseup.backend.email.service.EmailPublisher;
import com.riseup.backend.kafka.event.*;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import com.riseup.backend.kafka.service.KafkaEventPublisher;
import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.core.constants.enums.OrderStatus;
import com.riseup.backend.core.constants.enums.NotificationType;
import com.riseup.backend.orders.repository.OrderRepository;
import com.riseup.backend.saga.service.OrderSagaManager;
import com.riseup.backend.trades.domain.Trade;
import com.riseup.backend.trades.repository.TradeRepository;
import com.riseup.backend.notifications.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class OrderSagaCompletion {

    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;
    private final OrderSagaManager sagaManager;
    private final IdempotentConsumerService idempotencyService;
    private final NotificationService notificationService;
    private final EmailPublisher emailPublisher;
    private final KafkaEventPublisher kafkaEventPublisher;
    private final CacheManager cacheManager;

    @KafkaListener(
            topics = {"notification.events", "orders.events", "wallet.events"},
            groupId = "riseup-saga-completion-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        
        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker businessMarker = MarkerFactory.getMarker("BUSINESS");
        log.info(businessMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"riseup-saga-completion-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);


        if (value instanceof NotificationSentEvent event) {
            handleNotificationSent(record, event);
        } else if (value instanceof WalletReleasedEvent event) {
            handleWalletReleased(record, event);
        } else if (value instanceof WalletReservationFailedEvent event) {
            handleReservationFailed(record, event);
        } else if (value instanceof SagaFailedEvent event) {
            handleSagaFailed(record, event);
        }

        ack.acknowledge();
    }

    private void handleNotificationSent(ConsumerRecord<?, ?> record, NotificationSentEvent event) {
        String sagaId = event.getCorrelationId();
        idempotencyService.setupMdcContext(record, event);
        try {
            if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                return;
            }

            sagaManager.completeSaga(sagaId);

            if (event.getOrderId() != null) {
                Optional<Order> orderOpt = orderRepository.findById(event.getOrderId());
                if (orderOpt.isPresent()) {
                    Order order = orderOpt.get();
                    if (order.getStatus() == OrderStatus.PENDING) {
                        Optional<Trade> tradeOpt = tradeRepository.findByOrderId(order.getId());
                        if (tradeOpt.isPresent()) {
                            Trade trade = tradeOpt.get();
                            order.setStatus(OrderStatus.FILLED);
                            order.setFilledQuantity(trade.getQuantity());
                            order.setExecutionPrice(trade.getPrice());
                            order.setTotalAmount(trade.getTotalAmount());
                            orderRepository.save(order);

                            emailPublisher.publishOrderConfirmationEmail(order.getUser(), order);

                            notificationService.createNotification(
                                    order.getUser().getId(),
                                    "Order Executed",
                                    "Buy " + order.getQuantity() + " shares of " + order.getStock().getSymbol(),
                                    NotificationType.ORDER_EXECUTED
                            );

                            evictDashboardCache(order.getUser().getId());

                            // Publish final OrderExecutedEvent for downstream analytics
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
                    }
                }
            }
        } finally {
            idempotencyService.clearMdcContext();
        }
    }

    private void handleWalletReleased(ConsumerRecord<?, ?> record, WalletReleasedEvent event) {
        String sagaId = event.getCorrelationId();
        idempotencyService.setupMdcContext(record, event);
        try {
            if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                return;
            }

            sagaManager.completeCompensation(sagaId);

            // Publish SagaFailedEvent to trigger order cancellation and failure notification
            sagaManager.publishNextEvent(SagaFailedEvent.builder()
                    .sagaId(sagaId)
                    .correlationId(sagaId)
                    .userId(event.getUserId())
                    .orderId(event.getOrderId())
                    .orderReference(event.getOrderReference())
                    .reason("Saga execution failed, compensations finished successfully.")
                    .eventType("order.saga.failed")
                    .build());
        } finally {
            idempotencyService.clearMdcContext();
        }
    }

    private void handleReservationFailed(ConsumerRecord<?, ?> record, WalletReservationFailedEvent event) {
        String sagaId = event.getCorrelationId();
        idempotencyService.setupMdcContext(record, event);
        try {
            if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                return;
            }

            sagaManager.completeCompensation(sagaId);

            sagaManager.publishNextEvent(SagaFailedEvent.builder()
                    .sagaId(sagaId)
                    .correlationId(sagaId)
                    .userId(event.getUserId())
                    .orderId(event.getOrderId())
                    .orderReference(event.getOrderReference())
                    .reason("Reservation failed: " + event.getReason())
                    .eventType("order.saga.failed")
                    .build());
        } finally {
            idempotencyService.clearMdcContext();
        }
    }

    private void handleSagaFailed(ConsumerRecord<?, ?> record, SagaFailedEvent event) {
        String sagaId = event.getCorrelationId();
        idempotencyService.setupMdcContext(record, event);
        try {
            if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                return;
            }

            sagaManager.failSaga(sagaId, event.getReason());

            if (event.getOrderId() != null) {
                Optional<Order> orderOpt = orderRepository.findById(event.getOrderId());
                if (orderOpt.isPresent()) {
                    Order order = orderOpt.get();
                    if (order.getStatus() == OrderStatus.PENDING) {
                        order.setStatus(OrderStatus.REJECTED);
                        Order saved = orderRepository.save(order);

                        notificationService.createNotification(
                                order.getUser().getId(),
                                "Order Rejected",
                                "Order to buy " + order.getQuantity() + " shares of " + order.getStock().getSymbol() + " was rejected: " + event.getReason(),
                                NotificationType.ORDER_REJECTED
                        );

                        emailPublisher.publishOrderCancelledEmail(order.getUser(), saved);
                        evictDashboardCache(order.getUser().getId());

                        // Publish OrderCancelledEvent for downstream systems
                        kafkaEventPublisher.publish(OrderCancelledEvent.builder()
                                .userId(order.getUser().getId())
                                .eventType("order.cancelled")
                                .orderId(order.getId())
                                .orderReference(order.getOrderReference())
                                .symbol(order.getStock().getSymbol())
                                .reason(event.getReason())
                                .build());
                    }
                }
            }
        } finally {
            idempotencyService.clearMdcContext();
        }
    }

    private void evictDashboardCache(java.util.UUID userId) {
        try {
            org.springframework.cache.Cache cache = cacheManager.getCache("dashboard-summary");
            if (cache != null) {
                cache.evict(userId);
            }
        } catch (Exception e) {
            log.warn("Failed to evict dashboard cache for user {}", userId, e);
        }
    }
}
