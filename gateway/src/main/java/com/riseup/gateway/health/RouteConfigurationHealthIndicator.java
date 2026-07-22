package com.riseup.gateway.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.ReactiveHealthIndicator;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class RouteConfigurationHealthIndicator implements ReactiveHealthIndicator {

    private final RouteLocator routeLocator;

    public RouteConfigurationHealthIndicator(RouteLocator routeLocator) {
        this.routeLocator = routeLocator;
    }

    @Override
    public Mono<Health> health() {
        return routeLocator.getRoutes()
                .collectList()
                .map(routes -> {
                    if (routes.isEmpty()) {
                        return Health.down().withDetail("routes", "No routes defined").build();
                    }
                    return Health.up()
                            .withDetail("routesCount", routes.size())
                            .withDetail("routes", "Route definitions loaded successfully")
                            .build();
                })
                .onErrorResume(ex -> Mono.just(Health.down().withDetail("routes", "Error loading routes: " + ex.getMessage()).build()));
    }
}
