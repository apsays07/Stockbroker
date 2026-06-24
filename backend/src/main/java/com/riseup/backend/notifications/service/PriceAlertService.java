package com.riseup.backend.notifications.service;

import com.riseup.backend.notifications.dto.request.CreatePriceAlertRequest;
import com.riseup.backend.notifications.dto.response.PriceAlertResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PriceAlertService {
    PriceAlertResponse createAlert(UUID userId, CreatePriceAlertRequest request);
    Page<PriceAlertResponse> getAlerts(UUID userId, Pageable pageable);
    void deleteAlert(UUID userId, Long alertId);
}
