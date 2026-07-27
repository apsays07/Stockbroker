package com.riseup.backend.monitoring.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.DoubleAccumulator;

@Service
public class BusinessMetricsService {

    private final MeterRegistry meterRegistry;

    private final Counter registrationsCounter;
    private final Counter loginSuccessCounter;
    private final Counter loginFailureCounter;
    private final Counter passwordResetCounter;
    private final Counter otpGeneratedCounter;
    private final Counter otpVerifiedCounter;

    private final Counter ordersPlacedCounter;
    private final Counter ordersExecutedCounter;
    private final Counter ordersCancelledCounter;

    private final Counter depositsCounter;
    private final Counter withdrawalsCounter;

    private final Counter portfolioUpdatesCounter;

    private final Counter emailsSentCounter;
    private final Counter smsSentCounter;
    private final Counter pushNotificationsCounter;

    private final Counter auditEventsCounter;

    private final Counter kafkaPublishedCounter;
    private final Counter kafkaConsumedCounter;
    private final Counter kafkaDltCounter;

    private final AtomicInteger activeTraders = new AtomicInteger(0);
    private final AtomicLong todayOrders = new AtomicLong(0);
    private final AtomicLong todayTrades = new AtomicLong(0);
    private final DoubleAccumulator todayRevenue = new DoubleAccumulator(Double::sum, 0.0);
    private final DoubleAccumulator todayBrokerage = new DoubleAccumulator(Double::sum, 0.0);

    public BusinessMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        this.registrationsCounter = meterRegistry.counter("riseup.auth.register.total");
        this.loginSuccessCounter = meterRegistry.counter("riseup.auth.login.success.total");
        this.loginFailureCounter = meterRegistry.counter("riseup.auth.login.failed.total");
        this.passwordResetCounter = meterRegistry.counter("riseup.auth.password.reset.total");
        this.otpGeneratedCounter = meterRegistry.counter("riseup.auth.otp.generated.total");
        this.otpVerifiedCounter = meterRegistry.counter("riseup.auth.otp.verified.total");

        this.ordersPlacedCounter = meterRegistry.counter("riseup.trading.orders.placed.total");
        this.ordersExecutedCounter = meterRegistry.counter("riseup.trading.orders.executed.total");
        this.ordersCancelledCounter = meterRegistry.counter("riseup.trading.orders.cancelled.total");

        this.depositsCounter = meterRegistry.counter("riseup.wallet.deposits.total");
        this.withdrawalsCounter = meterRegistry.counter("riseup.wallet.withdrawals.total");

        this.portfolioUpdatesCounter = meterRegistry.counter("riseup.portfolio.updates.total");

        this.emailsSentCounter = meterRegistry.counter("riseup.notifications.emails.total");
        this.smsSentCounter = meterRegistry.counter("riseup.notifications.sms.total");
        this.pushNotificationsCounter = meterRegistry.counter("riseup.notifications.push.total");

        this.auditEventsCounter = meterRegistry.counter("riseup.audit.events.total");

        this.kafkaPublishedCounter = meterRegistry.counter("riseup.kafka.events.published.total");
        this.kafkaConsumedCounter = meterRegistry.counter("riseup.kafka.events.consumed.total");
        this.kafkaDltCounter = meterRegistry.counter("riseup.kafka.events.dlt.total");

        Gauge.builder("riseup.trading.active.traders", activeTraders, AtomicInteger::get).register(meterRegistry);
        Gauge.builder("riseup.trading.today.orders", todayOrders, AtomicLong::get).register(meterRegistry);
        Gauge.builder("riseup.trading.today.trades", todayTrades, AtomicLong::get).register(meterRegistry);
        Gauge.builder("riseup.revenue.today.total", todayRevenue, DoubleAccumulator::get).register(meterRegistry);
        Gauge.builder("riseup.revenue.today.brokerage", todayBrokerage, DoubleAccumulator::get).register(meterRegistry);
    }

    public void recordRegistration() { registrationsCounter.increment(); }
    public void recordLoginSuccess() { loginSuccessCounter.increment(); }
    public void recordLoginFailure() { loginFailureCounter.increment(); }
    public void recordPasswordReset() { passwordResetCounter.increment(); }
    public void recordOtpGenerated() { otpGeneratedCounter.increment(); }
    public void recordOtpVerified() { otpVerifiedCounter.increment(); }

    public void recordOrderPlaced() {
        ordersPlacedCounter.increment();
        todayOrders.incrementAndGet();
    }
    public void recordOrderExecuted(double amount, double brokerage) {
        ordersExecutedCounter.increment();
        todayTrades.incrementAndGet();
        todayRevenue.accumulate(brokerage);
        todayBrokerage.accumulate(brokerage);
    }
    public void recordOrderCancelled() { ordersCancelledCounter.increment(); }

    public void recordDeposit() { depositsCounter.increment(); }
    public void recordWithdrawal() { withdrawalsCounter.increment(); }
    public void recordPortfolioUpdate() { portfolioUpdatesCounter.increment(); }

    public void recordEmailSent() { emailsSentCounter.increment(); }
    public void recordSmsSent() { smsSentCounter.increment(); }
    public void recordPushNotificationSent() { pushNotificationsCounter.increment(); }

    public void recordAuditEvent() { auditEventsCounter.increment(); }

    public void recordKafkaPublished() { kafkaPublishedCounter.increment(); }
    public void recordKafkaConsumed() { kafkaConsumedCounter.increment(); }
    public void recordKafkaDlt() { kafkaDltCounter.increment(); }

    public void setActiveTraders(int count) { activeTraders.set(count); }
    public int getActiveTradersCount() { return activeTraders.get(); }
    public long getTodayOrdersCount() { return todayOrders.get(); }
    public long getTodayTradesCount() { return todayTrades.get(); }
    public double getTodayRevenue() { return todayRevenue.get(); }
    public double getTodayBrokerage() { return todayBrokerage.get(); }

    public void resetDailyStats() {
        todayOrders.set(0);
        todayTrades.set(0);
        todayRevenue.reset();
        todayBrokerage.reset();
    }
}
