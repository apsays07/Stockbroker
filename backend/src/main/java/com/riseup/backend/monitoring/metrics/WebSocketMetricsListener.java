package com.riseup.backend.monitoring.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class WebSocketMetricsListener {

    private final SimpUserRegistry userRegistry;
    private final AtomicInteger activeConnections = new AtomicInteger(0);
    private final Counter connectCounter;
    private final Counter disconnectCounter;
    private final Counter messagesSent;
    private final Counter messagesReceived;

    public WebSocketMetricsListener(SimpUserRegistry userRegistry, MeterRegistry meterRegistry) {
        this.userRegistry = userRegistry;
        this.connectCounter = meterRegistry.counter("riseup.websocket.connects.total");
        this.disconnectCounter = meterRegistry.counter("riseup.websocket.disconnects.total");
        this.messagesSent = meterRegistry.counter("riseup.websocket.messages.sent.total");
        this.messagesReceived = meterRegistry.counter("riseup.websocket.messages.received.total");

        Gauge.builder("riseup.websocket.active.connections", activeConnections, AtomicInteger::get)
                .register(meterRegistry);
    }

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        activeConnections.incrementAndGet();
        connectCounter.increment();
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        activeConnections.decrementAndGet();
        disconnectCounter.increment();
    }

    public void recordMessageSent() {
        messagesSent.increment();
    }

    public void recordMessageReceived() {
        messagesReceived.increment();
    }

    public int getActiveConnections() {
        return activeConnections.get();
    }

    public long getMessagesSent() {
        return (long) messagesSent.count();
    }

    public long getMessagesReceived() {
        return (long) messagesReceived.count();
    }
}
