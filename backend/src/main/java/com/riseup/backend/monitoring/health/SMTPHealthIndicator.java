package com.riseup.backend.monitoring.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.net.Socket;

@Component
public class SMTPHealthIndicator implements HealthIndicator {

    private final String host;
    private final int port;

    public SMTPHealthIndicator(
            @Value("${spring.mail.host:localhost}") String host,
            @Value("${spring.mail.port:25}") int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public Health health() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 2000);
            return Health.up()
                    .withDetail("host", host)
                    .withDetail("port", port)
                    .build();
        } catch (Exception e) {
            return Health.down(e)
                    .withDetail("host", host)
                    .withDetail("port", port)
                    .build();
        }
    }
}
