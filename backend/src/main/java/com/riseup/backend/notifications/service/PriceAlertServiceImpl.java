package com.riseup.backend.notifications.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.core.exception.ResourceConflictException;
import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.repository.StockRepository;
import com.riseup.backend.notifications.domain.PriceAlert;
import com.riseup.backend.notifications.dto.request.CreatePriceAlertRequest;
import com.riseup.backend.notifications.dto.response.PriceAlertResponse;
import com.riseup.backend.notifications.repository.PriceAlertRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class PriceAlertServiceImpl implements PriceAlertService {

    private final PriceAlertRepository priceAlertRepository;
    private final UserRepository userRepository;
    private final StockRepository stockRepository;

    public PriceAlertServiceImpl(
            PriceAlertRepository priceAlertRepository,
            UserRepository userRepository,
            StockRepository stockRepository) {
        this.priceAlertRepository = priceAlertRepository;
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
    }

    @Override
    public PriceAlertResponse createAlert(UUID userId, CreatePriceAlertRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Stock stock = stockRepository.findBySymbol(request.symbol())
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));

        // Check for duplicates
        boolean exists = priceAlertRepository.existsByUser_IdAndStock_IdAndTargetPriceAndAlertTypeAndTriggeredFalse(
                userId, stock.getId(), request.targetPrice(), request.alertType()
        );
        if (exists) {
            throw new ResourceConflictException("Price alert already exists");
        }

        PriceAlert alert = PriceAlert.builder()
                .user(user)
                .stock(stock)
                .targetPrice(request.targetPrice())
                .alertType(request.alertType())
                .isActive(true)
                .triggered(false)
                .build();

        PriceAlert saved = priceAlertRepository.save(alert);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PriceAlertResponse> getAlerts(UUID userId, Pageable pageable) {
        return priceAlertRepository.findByUser_Id(userId, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public void deleteAlert(UUID userId, Long alertId) {
        PriceAlert alert = priceAlertRepository.findByIdAndUser_Id(alertId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found or access denied"));
        priceAlertRepository.delete(alert);
    }

    private PriceAlertResponse mapToResponse(PriceAlert alert) {
        return new PriceAlertResponse(
                alert.getId(),
                alert.getStock().getSymbol(),
                alert.getTargetPrice(),
                alert.getAlertType(),
                alert.getIsActive(),
                alert.getTriggered(),
                alert.getCreatedAt()
        );
    }
}
