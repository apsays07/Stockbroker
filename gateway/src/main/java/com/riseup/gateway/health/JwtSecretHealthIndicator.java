package com.riseup.gateway.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.ReactiveHealthIndicator;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class JwtSecretHealthIndicator implements ReactiveHealthIndicator {

    private final String jwtSecret;

    public JwtSecretHealthIndicator(@Value("${jwt.secret:}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    @Override
    public Mono<Health> health() {
        if (jwtSecret == null || jwtSecret.isBlank()) {
            return Mono.just(Health.down().withDetail("jwtSecret", "Missing jwt.secret key").build());
        }
        if (jwtSecret.getBytes().length < 32) {
            return Mono.just(Health.down().withDetail("jwtSecret", "JWT secret key size is less than required 256 bits (32 bytes)").build());
        }
        return Mono.just(Health.up().withDetail("jwtSecret", "Configured and active").build());
    }
}
