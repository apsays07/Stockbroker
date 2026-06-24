package com.riseup.backend.marketdata.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RedisCacheService implements CacheService {

    private static final Logger log = LoggerFactory.getLogger(RedisCacheService.class);

    @Override
    public void put(String key, Object value) {
        log.debug("RedisCacheService: skeleton put called for key={}", key);
    }

    @Override
    public Object get(String key) {
        log.debug("RedisCacheService: skeleton get called for key={}", key);
        return null;
    }

    @Override
    public void evict(String key) {
        log.debug("RedisCacheService: skeleton evict called for key={}", key);
    }

    @Override
    public void clear() {
        log.debug("RedisCacheService: skeleton clear called");
    }
}
