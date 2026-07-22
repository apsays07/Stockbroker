package com.riseup.backend.admin.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.admin.dto.AdminPortfolioResponse;
import com.riseup.backend.admin.service.AdminPortfolioService;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.service.AuditService;
import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.portfolio.domain.Holding;
import com.riseup.backend.portfolio.repository.HoldingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class AdminPortfolioServiceImpl implements AdminPortfolioService {

    private final UserRepository userRepository;
    private final HoldingRepository holdingRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public AdminPortfolioServiceImpl(
            UserRepository userRepository,
            HoldingRepository holdingRepository,
            AuditService auditService,
            ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.holdingRepository = holdingRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Override
    public Page<AdminPortfolioResponse> getPortfoliosOverview(Pageable pageable) {
        Page<AdminPortfolioResponse> page = userRepository.findAll(pageable).map(user -> {
            List<Holding> holdings = holdingRepository.findByUser_Id(user.getId());
            BigDecimal investedAmount = BigDecimal.ZERO;
            BigDecimal currentValue = BigDecimal.ZERO;

            for (Holding h : holdings) {
                investedAmount = investedAmount.add(h.getInvestedValue());
                BigDecimal currentStockPrice = h.getStock().getCurrentPrice();
                currentValue = currentValue.add(BigDecimal.valueOf(h.getQuantity()).multiply(currentStockPrice));
            }

            BigDecimal profitLoss = currentValue.subtract(investedAmount);

            return new AdminPortfolioResponse(
                    user.getId(),
                    user.getEmail(),
                    investedAmount,
                    currentValue,
                    profitLoss
            );
        });

        // Log portfolio viewed audit event
        logAdminAction(adminEmailFromContext(), AuditActionType.PORTFOLIO_VIEWED, "PORTFOLIO_VIEWED", "Viewed portfolios list");

        return page;
    }

    private void logAdminAction(String adminEmail, AuditActionType actionType, String actionName, String reason) {
        try {
            UUID adminId = null;
            if (adminEmail != null && !adminEmail.equals("anonymousUser")) {
                adminId = userRepository.findByEmail(adminEmail).map(User::getId).orElse(null);
            }

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("action", actionName);
            metadata.put("adminId", adminId != null ? adminId.toString() : "SYSTEM");
            metadata.put("reason", reason);
            metadata.put("timestamp", Instant.now().toString());

            String jsonMetadata = objectMapper.writeValueAsString(metadata);
            auditService.logAction(adminId, actionType, jsonMetadata, "127.0.0.1");
        } catch (Exception e) {
            auditService.logAction(null, actionType, "Action: " + actionName + ", reason: " + reason, "127.0.0.1");
        }
    }

    private String adminEmailFromContext() {
        org.springframework.security.core.Authentication authentication = 
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "admin@riseup.com";
    }
}
