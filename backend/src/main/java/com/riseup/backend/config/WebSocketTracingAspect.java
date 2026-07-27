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
public class WebSocketTracingAspect {

    private final Tracer tracer;

    public WebSocketTracingAspect(Tracer tracer) {
        this.tracer = tracer;
    }

    @Around("execution(* com.riseup.backend.handler.IndicesWebSocketHandler.afterConnection*(..)) " +
            "|| execution(* com.riseup.backend.handler.IndicesWebSocketHandler.handleTransportError(..)) " +
            "|| execution(* com.riseup.backend.handler.IndicesWebSocketHandler.broadcast*(..))")
    public Object traceWebSocketHandler(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String spanName = "websocket.indices." + methodName;

        Span newSpan = tracer.nextSpan().name(spanName).start();
        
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

    @Around("execution(* com.riseup.backend.monitoring.metrics.WebSocketMetricsListener.handleWebSocket*(..))")
    public Object traceWebSocketMetrics(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String spanName = "websocket.stomp." + methodName;

        Span newSpan = tracer.nextSpan().name(spanName).start();
        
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
