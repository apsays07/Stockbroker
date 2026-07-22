package com.riseup.gateway.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.ReactiveHealthIndicator;
import org.springframework.cloud.client.discovery.ReactiveDiscoveryClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class BackendReactiveHealthIndicator implements ReactiveHealthIndicator {

    private final ReactiveDiscoveryClient discoveryClient;
    private final HttpClient httpClient;

    public BackendReactiveHealthIndicator(ReactiveDiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    @Override
    public Mono<Health> health() {
        return discoveryClient.getInstances("backend")
                .collectList()
                .flatMap(instances -> {
                    if (instances.isEmpty()) {
                        return Mono.just(Health.down().withDetail("backend", "No instances available in discovery").build());
                    }

                    return Flux.fromIterable(instances)
                            .flatMap(instance -> {
                                URI targetUri = instance.getUri().resolve("/actuator/health/readiness");
                                HttpRequest httpRequest = HttpRequest.newBuilder()
                                        .uri(targetUri)
                                        .timeout(Duration.ofSeconds(2))
                                        .GET()
                                        .build();

                                return Mono.fromCompletionStage(httpClient.sendAsync(httpRequest, HttpResponse.BodyHandlers.discarding()))
                                        .map(resp -> {
                                            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                                                return Health.up().withDetail(instance.getInstanceId(), "UP").build();
                                            } else {
                                                return Health.down().withDetail(instance.getInstanceId(), "DOWN: HTTP status " + resp.statusCode()).build();
                                            }
                                        })
                                        .onErrorResume(ex -> Mono.just(Health.down().withDetail(instance.getInstanceId(), "DOWN: " + ex.getMessage()).build()));
                            })
                            .collectList()
                            .map(healths -> {
                                boolean anyDown = healths.stream().anyMatch(h -> h.getStatus().equals(org.springframework.boot.actuate.health.Status.DOWN));
                                Health.Builder builder = anyDown ? Health.down() : Health.up();
                                healths.forEach(h -> h.getDetails().forEach(builder::withDetail));
                                return builder.build();
                            });
                })
                .onErrorResume(ex -> Mono.just(Health.down().withDetail("backend", "Error querying discovery: " + ex.getMessage()).build()));
    }
}
