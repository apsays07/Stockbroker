package com.riseup.gateway.filter;

import lombok.Data;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class ApiVersionFilterGatewayFilterFactory extends AbstractGatewayFilterFactory<ApiVersionFilterGatewayFilterFactory.Config> {

    public ApiVersionFilterGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getRawPath();
            
            if (path.startsWith("/api/v1/")) {
                String newPath = "/api/" + path.substring(8);
                ServerHttpRequest mutatedRequest = request.mutate()
                        .path(newPath)
                        .build();
                return chain.filter(exchange.mutate().request(mutatedRequest).build());
            } else if (path.startsWith("/api/v2/")) {
                String newPath = "/api/" + path.substring(8);
                ServerHttpRequest mutatedRequest = request.mutate()
                        .path(newPath)
                        .build();
                return chain.filter(exchange.mutate().request(mutatedRequest).build());
            }
            
            return chain.filter(exchange);
        };
    }

    @Data
    public static class Config {
    }
}
