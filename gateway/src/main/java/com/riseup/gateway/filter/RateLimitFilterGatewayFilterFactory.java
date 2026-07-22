package com.riseup.gateway.filter;

import com.riseup.backend.core.exception.RateLimitExceededException;
import com.riseup.gateway.config.RateLimitProperties;
import lombok.Data;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.util.List;

@Component
public class RateLimitFilterGatewayFilterFactory extends AbstractGatewayFilterFactory<RateLimitFilterGatewayFilterFactory.Config> {

    private final ReactiveStringRedisTemplate redisTemplate;
    private final RateLimitProperties rateLimitProperties;
    private final RedisScript<Long> redisScript;

    private static final String LUA_SCRIPT =
            "local key = KEYS[1]\n" +
            "local now = tonumber(ARGV[1])\n" +
            "local window = tonumber(ARGV[2])\n" +
            "local limit = tonumber(ARGV[3])\n" +
            "local clearBefore = now - window\n" +
            "redis.call('zremrangebyscore', key, 0, clearBefore)\n" +
            "local currentRequests = redis.call('zcard', key)\n" +
            "if currentRequests < limit then\n" +
            "    redis.call('zadd', key, now, now)\n" +
            "    redis.call('expire', key, math.ceil(window / 1000))\n" +
            "    return 1\n" +
            "else\n" +
            "    return 0\n" +
            "end";

    public RateLimitFilterGatewayFilterFactory(ReactiveStringRedisTemplate redisTemplate, RateLimitProperties rateLimitProperties) {
        super(Config.class);
        this.redisTemplate = redisTemplate;
        this.rateLimitProperties = rateLimitProperties;
        this.redisScript = RedisScript.of(LUA_SCRIPT, Long.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            InetSocketAddress remoteAddress = request.getRemoteAddress();
            String ip = (remoteAddress != null) ? remoteAddress.getAddress().getHostAddress() : "unknown";

            return ReactiveSecurityContextHolder.getContext()
                    .map(ctx -> ctx.getAuthentication())
                    .flatMap(auth -> {
                        boolean isAuthenticated = auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName());
                        String identifier;
                        int limit;
                        if (isAuthenticated) {
                            identifier = "rate:user:" + auth.getName();
                            limit = rateLimitProperties.getAuthenticated();
                        } else {
                            identifier = "rate:ip:" + ip;
                            limit = rateLimitProperties.getAnonymous();
                        }
                        return checkRateLimit(identifier, limit);
                    })
                    .defaultIfEmpty(false)
                    .flatMap(allowed -> {
                        if (allowed) {
                            return chain.filter(exchange);
                        } else {
                            return Mono.error(new RateLimitExceededException("Too many requests. Please try again later."));
                        }
                    })
                    .onErrorResume(RateLimitExceededException.class, Mono::error)
                    .onErrorResume(ex -> {
                        String identifier = "rate:ip:" + ip;
                        int limit = rateLimitProperties.getAnonymous();
                        return checkRateLimit(identifier, limit)
                                .flatMap(allowed -> {
                                    if (allowed) {
                                        return chain.filter(exchange);
                                    } else {
                                        return Mono.error(new RateLimitExceededException("Too many requests. Please try again later."));
                                    }
                                });
                    });
        };
    }

    private Mono<Boolean> checkRateLimit(String key, int limit) {
        long now = System.currentTimeMillis();
        long window = 60000;
        List<String> keys = List.of(key);
        
        return redisTemplate.execute(redisScript, keys, List.of(String.valueOf(now), String.valueOf(window), String.valueOf(limit)))
                .next()
                .map(result -> result == 1L)
                .onErrorReturn(true);
    }

    @Data
    public static class Config {
    }
}
