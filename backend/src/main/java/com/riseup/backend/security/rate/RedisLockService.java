package com.riseup.backend.security.rate;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;

@Service
@Slf4j
public class RedisLockService {

    private final RedisTemplate<String, Object> lockRedisTemplate;

    public RedisLockService(@Qualifier("lockRedisTemplate") RedisTemplate<String, Object> lockRedisTemplate) {
        this.lockRedisTemplate = lockRedisTemplate;
    }

    public boolean acquireLock(String key, String value, Duration duration) {
        String lockKey = "lock:" + key;
        try {
            return Boolean.TRUE.equals(lockRedisTemplate.opsForValue().setIfAbsent(lockKey, value, duration));
        } catch (Exception e) {
            log.warn("Failed to acquire Redis lock for key={}: {}. Falling back to true.", lockKey, e.getMessage());
            return true; // Fallback: default to true to avoid blocking application on Redis failure
        }
    }

    public void releaseLock(String key, String value) {
        String lockKey = "lock:" + key;
        try {
            String script = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";
            lockRedisTemplate.execute(new DefaultRedisScript<>(script, Long.class),
                    Collections.singletonList(lockKey), value);
        } catch (Exception e) {
            log.warn("Failed to release Redis lock for key={}: {}", lockKey, e.getMessage());
        }
    }
}
