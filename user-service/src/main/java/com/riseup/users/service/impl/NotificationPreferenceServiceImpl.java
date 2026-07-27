package com.riseup.users.service.impl;

import com.riseup.users.domain.User;
import com.riseup.users.domain.UserPreference;
import com.riseup.users.dto.NotificationPreferenceRequest;
import com.riseup.users.repository.UserPreferenceRepository;
import com.riseup.users.service.NotificationPreferenceService;
import com.riseup.users.service.OutboxService;
import com.riseup.backend.kafka.event.UserPreferenceUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class NotificationPreferenceServiceImpl implements NotificationPreferenceService {

    private final UserPreferenceRepository repository;
    private final OutboxService outboxService;

    @Override
    @Transactional(readOnly = true)
    public UserPreference getPreferences(User user) {
        return repository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultPreferences(user));
    }

    @Override
    public UserPreference updatePreferences(User user, NotificationPreferenceRequest request) {
        UserPreference pref = repository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultPreferences(user));

        pref.setEmailEnabled(request.emailEnabled());
        pref.setOrderNotifications(request.orderNotifications());
        pref.setWalletNotifications(request.walletNotifications());
        pref.setPortfolioNotifications(request.portfolioNotifications());
        pref.setPriceAlertNotifications(request.priceAlertNotifications());
        pref.setMarketingNotifications(request.marketingNotifications());

        UserPreference saved = repository.save(pref);

        // Publish replication update to Kafka outbox
        UserPreferenceUpdatedEvent event = UserPreferenceUpdatedEvent.builder()
                .userId(user.getId())
                .emailEnabled(saved.isEmailEnabled())
                .orderNotifications(saved.isOrderNotifications())
                .walletNotifications(saved.isWalletNotifications())
                .portfolioNotifications(saved.isPortfolioNotifications())
                .priceAlertNotifications(saved.isPriceAlertNotifications())
                .marketingNotifications(saved.isMarketingNotifications())
                .build();

        outboxService.saveEvent("USER_PREFERENCE", user.getId().toString(), "user.preference.updated", event);

        return saved;
    }

    private UserPreference createDefaultPreferences(User user) {
        UserPreference defaultPref = UserPreference.builder()
                .user(user)
                .emailEnabled(true)
                .orderNotifications(true)
                .walletNotifications(true)
                .portfolioNotifications(true)
                .priceAlertNotifications(true)
                .marketingNotifications(true)
                .build();
        return repository.save(defaultPref);
    }
}
