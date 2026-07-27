package com.riseup.wallet.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.*;
import com.riseup.wallet.entity.OutboxEvent;
import com.riseup.wallet.entity.OutboxStatus;
import com.riseup.wallet.entity.ProcessedEvent;
import com.riseup.wallet.repository.OutboxRepository;
import com.riseup.wallet.repository.ProcessedEventRepository;
import com.riseup.wallet.repository.WalletReservationRepository;
import com.riseup.wallet.service.WalletService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@Slf4j
public class SagaLifecycleConsumer {

    private final WalletService walletService;
    private final ProcessedEventRepository processedEventRepository;
    private final OutboxRepository outboxRepository;
    private final WalletReservationRepository walletReservationRepository;
    private final ObjectMapper objectMapper;

    public SagaLifecycleConsumer(
            WalletService walletService,
            ProcessedEventRepository processedEventRepository,
            OutboxRepository outboxRepository,
            WalletReservationRepository walletReservationRepository,
            ObjectMapper objectMapper) {
        this.walletService = walletService;
        this.processedEventRepository = processedEventRepository;
        this.outboxRepository = outboxRepository;
        this.walletReservationRepository = walletReservationRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = {"orders.events", "trade.events", "portfolio.events"},
            groupId = "riseup-wallet-saga-lifecycle-group",
            concurrency = "3"
    )
    @Transactional
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object event = record.value();
        
        if (event instanceof BaseEvent baseEvent) {
            String eventId = baseEvent.getEventId();
            
            // Check processing idempotency
            if (processedEventRepository.existsById(eventId)) {
                log.info("SagaLifecycleConsumer: Event {} already processed. Skipping.", eventId);
                ack.acknowledge();
                return;
            }

            log.info("SagaLifecycleConsumer: Processing event={}", event.getClass().getSimpleName());

            try {
                if (event instanceof OrderCreatedEvent orderEvent) {
                    handleOrderCreated(orderEvent);
                } else if (event instanceof TradeExecutedEvent tradeEvent) {
                    handleTradeExecuted(tradeEvent);
                } else if (event instanceof TradeExecutionFailedEvent failEvent) {
                    handleTradeFailed(failEvent);
                } else if (event instanceof PortfolioUpdateFailedEvent portfolioFailEvent) {
                    handlePortfolioFailed(portfolioFailEvent);
                } else if (event instanceof OrderCancelledEvent cancelEvent) {
                    handleOrderCancelled(cancelEvent);
                }

                // Mark processed
                processedEventRepository.save(new ProcessedEvent(eventId, Instant.now()));
            } catch (Exception ex) {
                log.error("Failed to process event {} in SagaLifecycleConsumer", eventId, ex);
                
                // If order reservation failed due to business rules (like insufficient balance), publish failure event
                if (event instanceof OrderCreatedEvent orderEvent && "BUY".equalsIgnoreCase(orderEvent.getDirection())) {
                    log.warn("OrderCreatedEvent failed. Publishing WalletReservationFailedEvent for saga {}", orderEvent.getCorrelationId());
                    
                    WalletReservationFailedEvent failedEvent = WalletReservationFailedEvent.builder()
                            .eventId(UUID.randomUUID().toString())
                            .eventType("wallet.reservation.failed")
                            .eventVersion("v1")
                            .timestamp(Instant.now())
                            .originService("wallet-service")
                            .correlationId(orderEvent.getCorrelationId())
                            .userId(orderEvent.getUserId())
                            .orderId(orderEvent.getOrderId())
                            .orderReference(orderEvent.getOrderReference())
                            .amount(orderEvent.getTotalAmount())
                            .reason(ex.getMessage())
                            .build();
                    saveOutboxEvent(failedEvent, "Wallet", orderEvent.getUserId().toString());
                    
                    // Mark processed to prevent retries for non-retryable balance validation issues
                    processedEventRepository.save(new ProcessedEvent(eventId, Instant.now()));
                    ack.acknowledge();
                    return;
                }
                
                throw ex; // Trigger standard Kafka retry and DLT mapping
            }
        }

        ack.acknowledge();
    }

    private void handleOrderCreated(OrderCreatedEvent event) {
        if ("BUY".equalsIgnoreCase(event.getDirection())) {
            log.info("OrderCreatedEvent: Reserving funds of {} for BUY order {}", event.getTotalAmount(), event.getOrderReference());
            walletService.reserveFunds(
                    event.getUserId(),
                    event.getTotalAmount(),
                    event.getOrderReference(),
                    event.getEventId()
            );

            // Publish legacy WalletReservedEvent for monolith coordination
            WalletReservedEvent reservedEvent = WalletReservedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("wallet.reserved")
                    .eventVersion("v1")
                    .timestamp(Instant.now())
                    .originService("wallet-service")
                    .correlationId(event.getCorrelationId())
                    .userId(event.getUserId())
                    .orderId(event.getOrderId())
                    .orderReference(event.getOrderReference())
                    .amount(event.getTotalAmount())
                    .matched("MARKET".equalsIgnoreCase(event.getOrderType()))
                    .symbol(event.getSymbol())
                    .quantity(event.getQuantity())
                    .direction(event.getDirection())
                    .build();
            saveOutboxEvent(reservedEvent, "Wallet", event.getUserId().toString());
        }
    }

    private void handleTradeExecuted(TradeExecutedEvent event) {
        boolean isBuy = walletReservationRepository.findByOrderReference(event.getOrderReference()).isPresent();
        if (isBuy) {
            log.info("TradeExecutedEvent: Committing reserved funds of {} for BUY order {}", event.getTotalAmount(), event.getOrderReference());
            walletService.commitReservedFunds(
                    event.getUserId(),
                    event.getTotalAmount(),
                    event.getOrderReference(),
                    event.getEventId()
            );
        } else {
            // For SELL orders, trade execution credits proceeds to the seller's wallet!
            log.info("TradeExecutedEvent: Crediting trade proceeds of {} to seller wallet for order {}", event.getTotalAmount(), event.getOrderReference());
            walletService.deposit(
                    event.getUserId(),
                    event.getTotalAmount(),
                    event.getEventId()
            );
        }
    }

    private void handleTradeFailed(TradeExecutionFailedEvent event) {
        if (event.getTotalAmount() != null && event.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            log.info("TradeExecutionFailedEvent: Releasing reserved funds of {} for order {}", event.getTotalAmount(), event.getOrderReference());
            walletService.releaseFunds(
                    event.getUserId(),
                    event.getTotalAmount(),
                    event.getOrderReference(),
                    event.getEventId()
            );

            // Publish legacy WalletReleasedEvent
            publishLegacyReleased(event.getUserId(), event.getOrderId(), event.getOrderReference(), event.getTotalAmount(), event.getCorrelationId());
        }
    }

    private void handlePortfolioFailed(PortfolioUpdateFailedEvent event) {
        log.info("PortfolioUpdateFailedEvent: Releasing remaining reserved funds for order {}", event.getOrderReference());
        walletService.releaseFunds(
                event.getUserId(),
                BigDecimal.ZERO,
                event.getOrderReference(),
                event.getEventId()
        );

        publishLegacyReleased(event.getUserId(), event.getOrderId(), event.getOrderReference(), BigDecimal.ZERO, event.getCorrelationId());
    }

    private void handleOrderCancelled(OrderCancelledEvent event) {
        log.info("OrderCancelledEvent: Releasing reserved funds for order {}", event.getOrderReference());
        walletService.releaseFunds(
                event.getUserId(),
                BigDecimal.ZERO,
                event.getOrderReference(),
                event.getEventId()
        );

        publishLegacyReleased(event.getUserId(), event.getOrderId(), event.getOrderReference(), BigDecimal.ZERO, event.getCorrelationId());
    }

    private void publishLegacyReleased(UUID userId, Long orderId, String orderRef, BigDecimal amount, String correlationId) {
        WalletReleasedEvent releasedEvent = WalletReleasedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("wallet.released")
                .eventVersion("v1")
                .timestamp(Instant.now())
                .originService("wallet-service")
                .correlationId(correlationId)
                .userId(userId)
                .orderId(orderId)
                .orderReference(orderRef)
                .amount(amount)
                .build();
        saveOutboxEvent(releasedEvent, "Wallet", userId.toString());
    }

    private void saveOutboxEvent(BaseEvent event, String aggregateType, String aggregateId) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .id(event.getEventId())
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .eventType(event.getEventType())
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();
            outboxRepository.save(outboxEvent);
        } catch (Exception ex) {
            log.error("Failed to serialize and save outbox event", ex);
        }
    }
}
