package com.riseup.notification.dispatcher;

import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.provider.NotificationProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ProviderResolver {

    private final Map<NotificationChannel, NotificationProvider> providerMap;

    public ProviderResolver(List<NotificationProvider> providers) {
        this.providerMap = providers.stream()
                .collect(Collectors.toMap(NotificationProvider::getChannel, Function.identity(), (p1, p2) -> p1));
    }

    public Optional<NotificationProvider> resolve(NotificationChannel channel) {
        return Optional.ofNullable(providerMap.get(channel));
    }
}
