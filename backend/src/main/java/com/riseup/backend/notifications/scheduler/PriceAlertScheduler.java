package com.riseup.backend.notifications.scheduler;

import com.riseup.backend.core.constants.enums.NotificationType;
import com.riseup.backend.core.constants.enums.PriceAlertType;
import com.riseup.backend.notifications.domain.PriceAlert;
import com.riseup.backend.notifications.repository.PriceAlertRepository;
import com.riseup.backend.notifications.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class PriceAlertScheduler {

    private static final Logger log = LoggerFactory.getLogger(PriceAlertScheduler.class);

    private final PriceAlertRepository priceAlertRepository;
    private final NotificationService notificationService;

    public PriceAlertScheduler(
            PriceAlertRepository priceAlertRepository,
            NotificationService notificationService) {
        this.priceAlertRepository = priceAlertRepository;
        this.notificationService = notificationService;
    }

    @Scheduled(fixedRate = 30000)
    @Transactional
    public void evaluatePriceAlerts() {
        log.debug("Evaluating active price alerts...");
        int pageSize = 100;
        Long lastId = 0L;
        List<PriceAlert> activeAlerts;

        do {
            Pageable pageable = PageRequest.of(0, pageSize);
            activeAlerts = priceAlertRepository.findByIsActiveTrueAndTriggeredFalseAndIdGreaterThanOrderByIdAsc(lastId, pageable);
            
            for (PriceAlert alert : activeAlerts) {
                lastId = alert.getId();
                
                BigDecimal currentPrice = alert.getStock().getCurrentPrice();
                BigDecimal targetPrice = alert.getTargetPrice();
                boolean trigger = false;

                if (alert.getAlertType() == PriceAlertType.ABOVE && currentPrice.compareTo(targetPrice) >= 0) {
                    trigger = true;
                } else if (alert.getAlertType() == PriceAlertType.BELOW && currentPrice.compareTo(targetPrice) <= 0) {
                    trigger = true;
                }

                if (trigger) {
                    alert.setTriggered(true);
                    alert.setIsActive(false);
                    priceAlertRepository.save(alert);

                    String msg = alert.getStock().getSymbol() + " has crossed target price ₹" + targetPrice;
                    notificationService.createNotification(
                            alert.getUser().getId(),
                            "Price Alert Triggered",
                            msg,
                            NotificationType.PRICE_ALERT
                    );
                    log.info("Price alert triggered for user {}, stock {}, price={}", alert.getUser().getId(), alert.getStock().getSymbol(), currentPrice);
                }
            }
        } while (!activeAlerts.isEmpty());
    }
}
