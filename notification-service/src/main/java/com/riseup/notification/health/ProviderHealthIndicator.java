package com.riseup.notification.health;

import com.riseup.notification.provider.NotificationProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProviderHealthIndicator implements HealthIndicator {

    private final List<NotificationProvider> providers;

    @Override
    public Health health() {
        Map<String, String> activeProviders = providers.stream()
                .collect(Collectors.toMap(p -> p.getChannel().name(), NotificationProvider::getProviderName));

        return Health.up()
                .withDetail("activeProviderCount", providers.size())
                .withDetail("providerStrategies", activeProviders)
                .build();
    }
}
