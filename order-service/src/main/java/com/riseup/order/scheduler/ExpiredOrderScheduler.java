package com.riseup.order.scheduler;

import com.riseup.order.entity.Order;
import com.riseup.order.entity.OrderStatus;
import com.riseup.order.repository.OrderRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@Slf4j
public class ExpiredOrderScheduler {

    private final OrderRepository orderRepository;
    private final Counter expiredOrdersCounter;

    public ExpiredOrderScheduler(OrderRepository orderRepository, MeterRegistry meterRegistry) {
        this.orderRepository = orderRepository;
        this.expiredOrdersCounter = meterRegistry.counter("orders_expired_total");
    }

    // Runs at 6:00 PM (18:00) every day, assuming market close
    @Scheduled(cron = "0 0 18 * * ?")
    @SchedulerLock(name = "ExpiredOrderScheduler_expirePendingOrders", lockAtMostFor = "50m", lockAtLeastFor = "10m")
    @Transactional
    public void expirePendingOrders() {
        log.info("Starting expiration sweep for pending orders...");
        Instant cutoff = Instant.now().minus(12, ChronoUnit.HOURS); // orders older than 12 hours
        int page = 0;
        int size = 100;
        boolean hasMore = true;

        while (hasMore) {
            List<Order> pending = orderRepository.findByStatusAndIdGreaterThanOrderByIdAsc(
                    OrderStatus.PENDING, 0L, PageRequest.of(page, size)
            );

            if (pending.isEmpty()) {
                break;
            }

            for (Order order : pending) {
                if (order.getCreatedAt().isBefore(cutoff)) {
                    log.info("Order Ref={} expired. Sweeping state.", order.getOrderReference());
                    order.setStatus(OrderStatus.EXPIRED);
                    orderRepository.save(order);
                    expiredOrdersCounter.increment();
                }
            }

            hasMore = pending.size() == size;
            page++;
        }
    }
}
