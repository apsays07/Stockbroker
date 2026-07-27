package com.riseup.backend.monitoring.metrics;

import com.riseup.backend.monitoring.service.BusinessMetricsService;
import com.riseup.backend.monitoring.service.PerformanceMetricsService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class MonitoringAspect {

    private final BusinessMetricsService businessMetricsService;
    private final PerformanceMetricsService performanceMetricsService;

    public MonitoringAspect(BusinessMetricsService businessMetricsService,
                            PerformanceMetricsService performanceMetricsService) {
        this.businessMetricsService = businessMetricsService;
        this.performanceMetricsService = performanceMetricsService;
    }



    @Around("execution(* com.riseup.backend.orders.service.OrderService.placeOrder(..))")
    public Object monitorOrderPlacement(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - startTime;
        businessMetricsService.recordOrderPlaced();
        performanceMetricsService.recordOrderPlacementTime(duration);
        return result;
    }

    @Around("execution(* com.riseup.backend.wallet.service.WalletService.deposit(..))")
    public Object monitorDeposit(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        businessMetricsService.recordDeposit();
        return result;
    }

    @Around("execution(* com.riseup.backend.wallet.service.WalletService.withdraw(..))")
    public Object monitorWithdraw(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        businessMetricsService.recordWithdrawal();
        return result;
    }

    @Around("execution(* com.riseup.backend.portfolio.service.PortfolioService.getPortfolio(..))")
    public Object monitorPortfolio(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - startTime;
        businessMetricsService.recordPortfolioUpdate();
        performanceMetricsService.recordPortfolioTime(duration);
        return result;
    }

    @Around("execution(* com.riseup.backend.kafka.service.KafkaEventPublisher.publish*(..))")
    public Object monitorKafkaPublish(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - startTime;
        performanceMetricsService.recordKafkaPublishTime(duration);
        businessMetricsService.recordKafkaPublished();
        return result;
    }
}
