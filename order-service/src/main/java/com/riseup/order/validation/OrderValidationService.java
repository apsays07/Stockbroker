package com.riseup.order.validation;

import com.riseup.order.exception.ResourceConflictException;
import com.riseup.order.exception.ResourceNotFoundException;
import com.riseup.order.entity.OrderType;
import com.riseup.order.entity.Stock;
import com.riseup.order.entity.TransactionType;
import com.riseup.order.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class OrderValidationService {

    private final OrderRepository orderRepository;
    private final RestClient restClient;

    public OrderValidationService(
            OrderRepository orderRepository,
            @Value("${app.monolith.url}") String monolithUrl) {
        this.orderRepository = orderRepository;
        this.restClient = RestClient.builder().baseUrl(monolithUrl).build();
    }

    public void validateOrder(UUID userId, Stock stock, OrderType orderType, TransactionType txType, int quantity, BigDecimal limitPrice) {
        if (quantity <= 0) {
            throw new ResourceConflictException("Quantity must be greater than zero");
        }

        if (!stock.isActive()) {
            throw new ResourceConflictException("Stock is currently not active");
        }

        // Market open status check (AMO bypasses market checks)
        if (orderType != OrderType.AMO && !"OPEN".equalsIgnoreCase(stock.getMarketStatus())) {
            throw new ResourceConflictException("Market is currently closed for this stock");
        }

        // Limit price checks
        if (orderType == OrderType.LIMIT) {
            if (limitPrice == null || limitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResourceConflictException("Limit price must be specified and greater than zero for LIMIT orders");
            }
        }

        // If SELL, validate holding balance synchronously via monolith REST call
        if (txType == TransactionType.SELL) {
            validateSellHoldings(userId, stock, quantity);
        }
    }

    @SuppressWarnings("unchecked")
    private void validateSellHoldings(UUID userId, Stock stock, int requestQty) {
        log.info("Validating holdings synchronously for user {} and stock {}", userId, stock.getSymbol());
        
        // Get JWT from SecurityContext
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new ResourceConflictException("Authentication context is not valid for holdings verification");
        }
        
        String jwtToken = jwtAuth.getToken().getTokenValue();

        try {
            // Call Monolith /api/portfolio/{symbol}
            ResponseEntity<Map<String, Object>> response = restClient.get()
                    .uri("/api/portfolio/{symbol}", stock.getSymbol())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        log.error("Monolith returned error status {} on holding query", res.getStatusCode());
                    })
                    .toEntity(new ParameterizedTypeReference<Map<String, Object>>() {});

            if (response.getStatusCode().isError() || response.getBody() == null) {
                throw new ResourceConflictException("Failed to verify holdings with portfolio service");
            }

            Map<String, Object> body = response.getBody();
            // Struct is: { status: "SUCCESS", message: "...", data: { symbol: "...", quantity: 10, ... } }
            Map<String, Object> data = (Map<String, Object>) body.get("data");
            if (data == null) {
                throw new ResourceConflictException("Holding not found for symbol: " + stock.getSymbol());
            }

            Integer ownedQty = (Integer) data.get("quantity");
            if (ownedQty == null) {
                ownedQty = 0;
            }

            int pendingSellQty = orderRepository.getPendingQuantitySum(userId, stock.getId(), TransactionType.SELL);
            
            if (ownedQty - pendingSellQty < requestQty) {
                throw new ResourceConflictException("Insufficient holding quantity available for sale. Owned: " + ownedQty + ", Pending Sell: " + pendingSellQty + ", Requested: " + requestQty);
            }

        } catch (Exception e) {
            log.error("Error querying holdings from monolith for user {}", userId, e);
            if (e instanceof ResourceConflictException) {
                throw (ResourceConflictException) e;
            }
            throw new ResourceConflictException("Failed to validate holdings: " + e.getMessage());
        }
    }
}
