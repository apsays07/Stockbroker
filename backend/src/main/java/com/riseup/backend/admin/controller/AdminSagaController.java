package com.riseup.backend.admin.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.orders.repository.OrderRepository;
import com.riseup.backend.saga.domain.*;
import com.riseup.backend.saga.repository.SagaAuditLogRepository;
import com.riseup.backend.saga.repository.SagaInstanceRepository;
import com.riseup.backend.saga.repository.SagaStepRepository;
import com.riseup.backend.saga.service.OrderSagaManager;
import com.riseup.backend.kafka.event.*;
import com.riseup.backend.trades.domain.Trade;
import com.riseup.backend.trades.repository.TradeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/sagas")
@Tag(name = "Admin Saga Management", description = "Endpoints for monitoring and executing recovery on distributed Sagas")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminSagaController {

    private final SagaInstanceRepository sagaInstanceRepository;
    private final SagaStepRepository sagaStepRepository;
    private final SagaAuditLogRepository sagaAuditLogRepository;
    private final OrderSagaManager sagaManager;
    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;

    @GetMapping
    @Operation(summary = "Get All Sagas", description = "Retrieves all distributed saga instances")
    public ResponseEntity<ApiResponse<List<SagaInstance>>> getAllSagas() {
        log.info("Admin request to fetch all sagas");
        List<SagaInstance> instances = sagaInstanceRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success(instances, "All saga instances retrieved successfully."));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Saga Details", description = "Retrieves details of a specific saga by its sagaId")
    public ResponseEntity<ApiResponse<SagaInstance>> getSagaDetails(@PathVariable("id") String id) {
        log.info("Admin request to fetch saga ID={}", id);
        SagaInstance instance = sagaInstanceRepository.findBySagaId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Saga instance not found for ID: " + id));
        return ResponseEntity.ok(ApiResponse.success(instance, "Saga instance details retrieved."));
    }

    @GetMapping("/{id}/timeline")
    @Operation(summary = "Get Saga State Timeline", description = "Retrieves chronological log of state transitions for a specific saga")
    public ResponseEntity<ApiResponse<List<SagaAuditLog>>> getSagaTimeline(@PathVariable("id") String id) {
        log.info("Admin request to fetch state timeline for saga ID={}", id);
        List<SagaAuditLog> auditLogs = sagaAuditLogRepository.findBySagaIdOrderByCreatedAtAsc(id);
        return ResponseEntity.ok(ApiResponse.success(auditLogs, "Saga state timeline retrieved."));
    }

    @GetMapping("/active")
    @Operation(summary = "Get Active Sagas", description = "Retrieves all sagas currently in active state (STARTED or IN_PROGRESS)")
    public ResponseEntity<ApiResponse<List<SagaInstance>>> getActiveSagas() {
        log.info("Admin request to fetch active sagas");
        List<SagaInstance> instances = sagaInstanceRepository.findByStatusIn(List.of(SagaStatus.STARTED, SagaStatus.IN_PROGRESS));
        return ResponseEntity.ok(ApiResponse.success(instances, "Active saga instances retrieved."));
    }

    @GetMapping("/failed")
    @Operation(summary = "Get Failed Sagas", description = "Retrieves all sagas in FAILED state")
    public ResponseEntity<ApiResponse<List<SagaInstance>>> getFailedSagas() {
        log.info("Admin request to fetch failed sagas");
        List<SagaInstance> instances = sagaInstanceRepository.findByStatus(SagaStatus.FAILED);
        return ResponseEntity.ok(ApiResponse.success(instances, "Failed saga instances retrieved."));
    }

    @PostMapping("/{id}/retry")
    @Operation(summary = "Retry Saga step", description = "Manually retries the last failed step of the saga")
    public ResponseEntity<ApiResponse<Void>> retrySaga(@PathVariable("id") String id) {
        log.info("Admin request to retry saga ID={}", id);
        SagaInstance instance = sagaInstanceRepository.findBySagaId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Saga instance not found: " + id));

        List<SagaStep> steps = sagaStepRepository.findBySagaId(id);
        SagaStep failedStep = steps.stream()
                .filter(s -> "FAILED".equals(s.getStatus()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No failed step found for saga: " + id));

        failedStep.setStatus("STARTED");
        failedStep.setRetries(0);
        sagaStepRepository.save(failedStep);

        triggerStepEvent(instance, failedStep.getStepName());

        return ResponseEntity.ok(ApiResponse.success(null, "Saga step " + failedStep.getStepName() + " retry triggered successfully."));
    }

    @PostMapping("/{id}/resume")
    @Operation(summary = "Resume Saga", description = "Manually resumes a stalled saga by republishing the event for the current step")
    public ResponseEntity<ApiResponse<Void>> resumeSaga(@PathVariable("id") String id) {
        log.info("Admin request to resume saga ID={}", id);
        SagaInstance instance = sagaInstanceRepository.findBySagaId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Saga instance not found: " + id));

        String currentStep = instance.getCurrentStep();
        if (currentStep == null) {
            currentStep = "WALLET_RESERVE"; // Default first step
        }

        triggerStepEvent(instance, currentStep);

        return ResponseEntity.ok(ApiResponse.success(null, "Saga resumption for step " + currentStep + " triggered."));
    }

    @PostMapping("/{id}/compensate")
    @Operation(summary = "Compensate Saga", description = "Manually triggers compensation rollback steps on the saga")
    public ResponseEntity<ApiResponse<Void>> compensateSaga(@PathVariable("id") String id) {
        log.info("Admin request to compensate saga ID={}", id);
        SagaInstance instance = sagaInstanceRepository.findBySagaId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Saga instance not found: " + id));

        sagaManager.startCompensation(id);

        List<SagaStep> steps = sagaStepRepository.findBySagaId(id);
        boolean hasPortfolio = steps.stream().anyMatch(s -> "PORTFOLIO_UPDATE".equals(s.getStepName()) && "COMPLETED".equals(s.getStatus()));
        boolean hasTrade = steps.stream().anyMatch(s -> "TRADE_EXECUTE".equals(s.getStepName()) && "COMPLETED".equals(s.getStatus()));
        boolean hasWallet = steps.stream().anyMatch(s -> "WALLET_RESERVE".equals(s.getStepName()) && "COMPLETED".equals(s.getStatus()));

        if (hasPortfolio) {
            sagaManager.publishCompensationEvent(PortfolioUpdateFailedEvent.builder()
                    .sagaId(id)
                    .correlationId(id)
                    .userId(instance.getUserId())
                    .orderId(instance.getOrderId())
                    .eventType("portfolio.update.failed")
                    .reason("Manual Admin Compensation Request")
                    .build());
        } else if (hasTrade || hasWallet) {
            sagaManager.publishCompensationEvent(TradeExecutionFailedEvent.builder()
                    .sagaId(id)
                    .correlationId(id)
                    .userId(instance.getUserId())
                    .orderId(instance.getOrderId())
                    .eventType("trade.execution.failed")
                    .reason("Manual Admin Compensation Request")
                    .build());
        } else {
            // Cancel order directly
            try {
                if (instance.getOrderId() != null) {
                    Order order = orderRepository.findById(instance.getOrderId()).orElse(null);
                    if (order != null) {
                        order.setStatus(com.riseup.backend.core.constants.enums.OrderStatus.REJECTED);
                        orderRepository.save(order);
                    }
                }
                sagaManager.completeCompensation(id);
            } catch (Exception e) {
                sagaManager.failCompensation(id, e.getMessage());
            }
        }

        return ResponseEntity.ok(ApiResponse.success(null, "Saga compensation sequence initiated."));
    }

    private void triggerStepEvent(SagaInstance instance, String stepName) {
        String sagaId = instance.getSagaId();
        Order order = orderRepository.findById(instance.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + instance.getOrderId()));

        switch (stepName) {
            case "WALLET_RESERVE":
                sagaManager.publishNextEvent(OrderCreatedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(instance.getUserId())
                        .orderId(instance.getOrderId())
                        .orderReference(order.getOrderReference())
                        .symbol(order.getStock().getSymbol())
                        .quantity(order.getQuantity())
                        .price(order.getLimitPrice() != null ? order.getLimitPrice() : order.getStock().getCurrentPrice())
                        .orderType(order.getOrderType().name())
                        .direction(order.getTransactionType().name())
                        .totalAmount(order.getTotalAmount())
                        .eventType("order.created")
                        .build());
                break;
            case "TRADE_EXECUTE":
                sagaManager.publishNextEvent(WalletReservedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(instance.getUserId())
                        .orderId(instance.getOrderId())
                        .orderReference(order.getOrderReference())
                        .amount(order.getTotalAmount())
                        .matched(true)
                        .eventType("wallet.reserved")
                        .build());
                break;
            case "PORTFOLIO_UPDATE":
                Optional<Trade> tradeOpt = tradeRepository.findByOrderId(order.getId());
                Trade trade = tradeOpt.orElse(null);
                sagaManager.publishNextEvent(TradeExecutedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(instance.getUserId())
                        .orderId(instance.getOrderId())
                        .orderReference(order.getOrderReference())
                        .symbol(order.getStock().getSymbol())
                        .quantity(order.getQuantity())
                        .executionPrice(trade != null ? trade.getPrice() : order.getStock().getCurrentPrice())
                        .totalAmount(trade != null ? trade.getTotalAmount() : order.getTotalAmount())
                        .tradeReference(trade != null ? trade.getTradeReference() : "MANUAL-RETRY")
                        .eventType("trade.executed")
                        .build());
                break;
            case "SEND_NOTIFICATION":
                sagaManager.publishNextEvent(PortfolioUpdatedEvent.builder()
                        .sagaId(sagaId)
                        .correlationId(sagaId)
                        .userId(instance.getUserId())
                        .orderId(instance.getOrderId())
                        .orderReference(order.getOrderReference())
                        .symbol(order.getStock().getSymbol())
                        .quantity(order.getQuantity())
                        .eventType("portfolio.updated")
                        .build());
                break;
            default:
                throw new IllegalArgumentException("Unknown step name: " + stepName);
        }
    }
}
