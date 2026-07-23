package com.riseup.notification.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.*;
import com.riseup.notification.dispatcher.NotificationDispatcher;
import com.riseup.notification.entity.ProcessedEvent;
import com.riseup.notification.entity.User;
import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationPriority;
import com.riseup.notification.repository.ProcessedEventRepository;
import com.riseup.notification.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class DomainEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(DomainEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final NotificationDispatcher notificationDispatcher;
    private final ProcessedEventRepository processedEventRepository;
    private final UserRepository userRepository;

    public DomainEventConsumer(ObjectMapper objectMapper, NotificationDispatcher notificationDispatcher,
                               ProcessedEventRepository processedEventRepository, UserRepository userRepository) {
        this.objectMapper = objectMapper;
        this.notificationDispatcher = notificationDispatcher;
        this.processedEventRepository = processedEventRepository;
        this.userRepository = userRepository;
    }

    @KafkaListener(topics = {"order.events", "trade.events", "wallet.events", "user.events", "ipo.events", "report.events", "market.events"}, groupId = "notification-service-group")
    public void consumeDomainEvent(String recordJson, Acknowledgment ack) {
        try {
            log.info("Received domain event payload: {}", recordJson);
            Map<String, Object> map = objectMapper.readValue(recordJson, Map.class);
            String eventId = (String) map.get("eventId");
            String eventType = (String) map.get("eventType");

            if (eventId != null && processedEventRepository.existsById(eventId)) {
                log.info("Skipping duplicate processed event ID: {}", eventId);
                ack.acknowledge();
                return;
            }

            if (eventType != null) {
                switch (eventType) {
                    case "OrderExecutedEvent":
                        OrderExecutedEvent orderExec = objectMapper.readValue(recordJson, OrderExecutedEvent.class);
                        handleOrderExecuted(orderExec);
                        break;
                    case "OrderCancelledEvent":
                        OrderCancelledEvent orderCancel = objectMapper.readValue(recordJson, OrderCancelledEvent.class);
                        handleOrderCancelled(orderCancel);
                        break;
                    case "TradeCompletedEvent":
                    case "TradeExecutedEvent":
                        TradeExecutedEvent tradeExec = objectMapper.readValue(recordJson, TradeExecutedEvent.class);
                        handleTradeExecuted(tradeExec);
                        break;
                    case "FundsAddedEvent":
                    case "FundsCreditedEvent":
                        FundsCreditedEvent fundsCredit = objectMapper.readValue(recordJson, FundsCreditedEvent.class);
                        handleFundsCredited(fundsCredit);
                        break;
                    case "PortfolioUpdatedEvent":
                        PortfolioUpdatedEvent portUpdate = objectMapper.readValue(recordJson, PortfolioUpdatedEvent.class);
                        handlePortfolioUpdated(portUpdate);
                        break;
                    case "IPOAllottedEvent":
                        IPOAllottedEvent ipoAllot = objectMapper.readValue(recordJson, IPOAllottedEvent.class);
                        handleIPOAllotted(ipoAllot);
                        break;
                    case "ReportCompletedEvent":
                        ReportCompletedEvent reportComp = objectMapper.readValue(recordJson, ReportCompletedEvent.class);
                        handleReportCompleted(reportComp);
                        break;
                    case "PriceAlertTriggeredEvent":
                        PriceAlertTriggeredEvent priceAlert = objectMapper.readValue(recordJson, PriceAlertTriggeredEvent.class);
                        handlePriceAlertTriggered(priceAlert);
                        break;
                    case "UserCreatedEvent":
                    case "UserRegisteredEvent":
                        UserCreatedEvent userCreated = objectMapper.readValue(recordJson, UserCreatedEvent.class);
                        handleUserCreated(userCreated);
                        break;
                    default:
                        log.debug("Event type {} not configured for notification dispatch", eventType);
                        break;
                }
            }

            if (eventId != null) {
                processedEventRepository.save(ProcessedEvent.builder()
                        .eventId(eventId)
                        .eventType(eventType != null ? eventType : "UNKNOWN")
                        .build());
            }

            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process domain event in notification consumer: {}", e.getMessage(), e);
            ack.acknowledge();
        }
    }

    private void handleOrderExecuted(OrderExecutedEvent event) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("symbol", event.getSymbol());
        vars.put("direction", event.getDirection());
        vars.put("quantity", event.getQuantity());
        vars.put("executionPrice", event.getExecutionPrice());

        dispatchToUser(event.getEventId(), event.getUserId(), NotificationChannel.IN_APP, NotificationCategory.ORDER,
                NotificationPriority.HIGH, "ORDER_EXECUTED", vars);
    }

    private void handleOrderCancelled(OrderCancelledEvent event) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("symbol", event.getSymbol());
        vars.put("reason", event.getReason());

        dispatchToUser(event.getEventId(), event.getUserId(), NotificationChannel.IN_APP, NotificationCategory.ORDER,
                NotificationPriority.NORMAL, "ORDER_CANCELLED", vars);
    }

    private void handleTradeExecuted(TradeExecutedEvent event) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("symbol", event.getSymbol());
        vars.put("quantity", event.getQuantity());
        vars.put("executionPrice", event.getExecutionPrice());
        vars.put("tradeReference", event.getTradeReference());

        dispatchToUser(event.getEventId(), event.getUserId(), NotificationChannel.IN_APP, NotificationCategory.TRADE,
                NotificationPriority.HIGH, "TRADE_EXECUTED", vars);
    }

    private void handleFundsCredited(FundsCreditedEvent event) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("amount", event.getAmount());

        dispatchToUser(event.getEventId(), event.getUserId(), NotificationChannel.IN_APP, NotificationCategory.WALLET,
                NotificationPriority.NORMAL, "FUNDS_ADDED", vars);
    }

    private void handlePortfolioUpdated(PortfolioUpdatedEvent event) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("symbol", event.getSymbol());
        vars.put("quantity", event.getQuantity());

        dispatchToUser(event.getEventId(), event.getUserId(), NotificationChannel.IN_APP, NotificationCategory.PORTFOLIO,
                NotificationPriority.NORMAL, "PORTFOLIO_UPDATED", vars);
    }

    private void handleIPOAllotted(IPOAllottedEvent event) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("symbol", event.getSymbol());
        vars.put("sharesAllotted", event.getSharesAllotted());
        vars.put("pricePerShare", event.getPricePerShare());

        dispatchToUser(event.getEventId(), event.getUserId(), NotificationChannel.IN_APP, NotificationCategory.IPO,
                NotificationPriority.HIGH, "IPO_ALLOTTED", vars);
    }

    private void handleReportCompleted(ReportCompletedEvent event) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("reportType", event.getReportType());
        vars.put("reportId", event.getReportId());

        dispatchToUser(event.getEventId(), event.getUserId(), NotificationChannel.IN_APP, NotificationCategory.REPORT,
                NotificationPriority.NORMAL, "REPORT_COMPLETED", vars);
    }

    private void handlePriceAlertTriggered(PriceAlertTriggeredEvent event) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("symbol", event.getSymbol());
        vars.put("targetPrice", event.getTargetPrice());
        vars.put("currentPrice", event.getCurrentPrice());

        dispatchToUser(event.getEventId(), event.getUserId(), NotificationChannel.IN_APP, NotificationCategory.PRICE_ALERT,
                NotificationPriority.HIGH, "PRICE_ALERT_TRIGGERED", vars);
    }

    private void handleUserCreated(UserCreatedEvent event) {
        if (event.getUserId() != null && !userRepository.existsById(event.getUserId())) {
            User user = User.builder()
                    .id(event.getUserId())
                    .email(event.getEmail() != null ? event.getEmail() : "user@riseup.com")
                    .username(event.getUserId().toString())
                    .firstName("User")
                    .lastName("RiseUp")
                    .build();
            userRepository.save(user);
            log.info("Saved user replica profile for {}", event.getUserId());
        }
    }

    private void dispatchToUser(String eventId, UUID userId, NotificationChannel channel, NotificationCategory category,
                                NotificationPriority priority, String templateKey, Map<String, Object> vars) {
        if (userId == null) return;
        String recipient = userId.toString();
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent() && userOpt.get().getEmail() != null) {
            recipient = userOpt.get().getEmail();
        }

        notificationDispatcher.dispatch("riseup-enterprise", eventId, userId, recipient,
                channel, category, priority, templateKey, vars);
    }
}
