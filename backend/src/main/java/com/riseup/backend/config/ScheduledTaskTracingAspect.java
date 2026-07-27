package com.riseup.backend.config;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ScheduledTaskTracingAspect {

    private final Tracer tracer;

    public ScheduledTaskTracingAspect(Tracer tracer) {
        this.tracer = tracer;
    }

    @Around("@annotation(org.springframework.scheduling.annotation.Scheduled)")
    public Object traceScheduled(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String spanName = "scheduled." + className + "." + methodName;

        // Start a new trace/span since scheduled tasks run outside of request scopes
        Span newSpan = tracer.nextSpan().name(spanName);
        newSpan.start();

        MDC.put("traceId", newSpan.context().traceId());
        MDC.put("spanId", newSpan.context().spanId());

        try (Tracer.SpanInScope ws = tracer.withSpan(newSpan)) {
            return joinPoint.proceed();
        } catch (Throwable e) {
            newSpan.error(e);
            throw e;
        } finally {
            newSpan.end();
            MDC.remove("traceId");
            MDC.remove("spanId");
        }
    }
}
