package com.riseup.backend.marketdata.cache;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
@Primary
public class InMemoryCacheService implements CacheService {

    private final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();

    @Override
    public void put(String key, Object value) {
        if (key != null && value != null) {
            cache.put(key, value);
        }
    }

    @Override
    public Object get(String key) {
        return key != null ? cache.get(key) : null;
    }

    @Override
    public void evict(String key) {
        if (key != null) {
            cache.remove(key);
        }
    }

    @Override
    public void clear() {
        cache.clear();
    }
}
