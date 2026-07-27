package com.riseup.order.scheduler;

import com.riseup.backend.kafka.event.WalletReservedEvent;
import com.riseup.order.entity.Order;
import com.riseup.order.entity.OrderStatus;
import com.riseup.order.entity.OrderType;
import com.riseup.order.entity.TransactionType;
import com.riseup.order.repository.OrderRepository;
import com.riseup.order.service.OutboxService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Component
@Slf4j
public class PriceExecutionScheduler {

    private final OrderRepository orderRepository;
    private final OutboxService outboxService;
    private final RestTemplate restTemplate;
    
    @Value("${app.monolith.url}")
    private String monolithUrl;

    @Value("${jwt.secret}")
    private String jwtSecret;

    private final Counter matchedOrdersCounter;
    private final Timer schedulerDurationTimer;

    public PriceExecutionScheduler(
            OrderRepository orderRepository,
            OutboxService outboxService,
            MeterRegistry meterRegistry) {
        this.orderRepository = orderRepository;
        this.outboxService = outboxService;
        this.restTemplate = new RestTemplate();
        this.matchedOrdersCounter = meterRegistry.counter("limit_orders_matched_total");
        this.schedulerDurationTimer = meterRegistry.timer("price_execution_scheduler_duration");
    }

    @Scheduled(fixedRate = 5000)
    @SchedulerLock(name = "PriceExecutionScheduler_matchLimitOrders", lockAtMostFor = "4s", lockAtLeastFor = "1s")
    public void matchLimitOrders() {
        schedulerDurationTimer.record(() -> {
            log.debug("PriceExecutionScheduler: checking pending limit orders...");
            
            // 1. Process pending BUY orders (Limit price DESC, CreatedAt ASC)
            processBuyOrders();

            // 2. Process pending SELL orders (Limit price ASC, CreatedAt ASC)
            processSellOrders();
        });
    }

    private void processBuyOrders() {
        int page = 0;
        int size = 100;
        boolean hasMore = true;

        while (hasMore) {
            List<Order> pendingBuys = orderRepository.findByStatusAndIdGreaterThanOrderByIdAsc(
                    OrderStatus.PENDING, 0L, PageRequest.of(page, size)
            );
            
            if (pendingBuys.isEmpty()) {
                break;
            }

            // Filter & sort in memory by Price-Time priority for BUY orders
            List<Order> buyLimitOrders = pendingBuys.stream()
                    .filter(o -> o.getTransactionType() == TransactionType.BUY && o.getOrderType() == OrderType.LIMIT)
                    .sorted(Comparator.comparing(Order::getLimitPrice).reversed().thenComparing(Order::getCreatedAt))
                    .toList();

            for (Order order : buyLimitOrders) {
                // Check stock active status
                if (!order.getStock().isActive() || !"OPEN".equalsIgnoreCase(order.getStock().getMarketStatus())) {
                    continue;
                }

                BigDecimal currentPrice = order.getStock().getCurrentPrice();
                BigDecimal limitPrice = order.getLimitPrice();

                if (currentPrice.compareTo(limitPrice) <= 0) {
                    log.info("Matching LIMIT BUY order found: Ref={}, currentPrice={}, limitPrice={}", 
                            order.getOrderReference(), currentPrice, limitPrice);
                    executeBuyOrder(order);
                }
            }

            hasMore = pendingBuys.size() == size;
            page++;
        }
    }

    private void processSellOrders() {
        int page = 0;
        int size = 100;
        boolean hasMore = true;

        while (hasMore) {
            List<Order> pendingSells = orderRepository.findByStatusAndIdGreaterThanOrderByIdAsc(
                    OrderStatus.PENDING, 0L, PageRequest.of(page, size)
            );

            if (pendingSells.isEmpty()) {
                break;
            }

            // Filter & sort in memory by Price-Time priority for SELL orders
            List<Order> sellLimitOrders = pendingSells.stream()
                    .filter(o -> o.getTransactionType() == TransactionType.SELL && o.getOrderType() == OrderType.LIMIT)
                    .sorted(Comparator.comparing(Order::getLimitPrice).thenComparing(Order::getCreatedAt))
                    .toList();

            for (Order order : sellLimitOrders) {
                // Check stock active status
                if (!order.getStock().isActive() || !"OPEN".equalsIgnoreCase(order.getStock().getMarketStatus())) {
                    continue;
                }

                BigDecimal currentPrice = order.getStock().getCurrentPrice();
                BigDecimal limitPrice = order.getLimitPrice();

                if (currentPrice.compareTo(limitPrice) >= 0) {
                    log.info("Matching LIMIT SELL order found: Ref={}, currentPrice={}, limitPrice={}", 
                            order.getOrderReference(), currentPrice, limitPrice);
                    executeSellOrder(order);
                }
            }

            hasMore = pendingSells.size() == size;
            page++;
        }
    }

    private void executeBuyOrder(Order order) {
        // Publish WalletReservedEvent(matched=true) to Kafka via Outbox to let monolith Saga continue
        String sagaId = UUID.randomUUID().toString(); // Fallback sagaId or match to existing if tracked
        
        WalletReservedEvent event = WalletReservedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .sagaId(sagaId)
                .correlationId(sagaId)
                .userId(order.getUser().getId())
                .orderId(order.getId())
                .orderReference(order.getOrderReference())
                .amount(order.getTotalAmount())
                .matched(true)
                .symbol(order.getStock().getSymbol())
                .quantity(order.getQuantity())
                .direction(order.getTransactionType().name())
                .eventType("wallet.reserved")
                .build();

        outboxService.saveEvent(event, "Order", order.getId().toString());
        matchedOrdersCounter.increment();
    }

    @Transactional
    public void executeSellOrder(Order order) {
        try {
            // Background REST request to Monolith's /api/trades/sell
            String jwtToken = generateSystemJwt(order.getUser().getEmail());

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

                matchedOrdersCounter.increment();
                log.info("LIMIT SELL order execution completed successfully for Ref={}", order.getOrderReference());
            } else {
                throw new RuntimeException("Monolith sell execution returned status: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("Failed to execute LIMIT SELL order Ref={}", order.getOrderReference(), e);
        }
    }

    private String generateSystemJwt(String email) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60000)) // Valid for 1 minute
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}
