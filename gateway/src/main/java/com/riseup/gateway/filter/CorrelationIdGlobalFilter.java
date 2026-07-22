package com.riseup.gateway.filter;

import com.riseup.backend.core.constants.ApiConstants;
import com.riseup.backend.core.util.LogMasker;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CorrelationIdGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String correlationId = request.getHeaders().getFirst(ApiConstants.CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        String finalCorrelationId = LogMasker.mask(correlationId);
        exchange.getResponse().getHeaders().add(ApiConstants.CORRELATION_ID_HEADER, finalCorrelationId);

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(r -> r.header(ApiConstants.CORRELATION_ID_HEADER, finalCorrelationId))
                .build();

        return chain.filter(mutatedExchange)
                .contextWrite(context -> context.put(ApiConstants.TRACE_ID_KEY, finalCorrelationId));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}

