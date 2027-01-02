package com.vivek.lab.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implements the Cache-Aside (Lazy Loading) pattern with:
 * 1. TTL (Time-To-Live) to prevent stale data.
 * 2. Graceful fallback to DB if Redis throws a connection timeout/exception.
 * 3. Explicit cache eviction on updates to maintain data consistency.
 */
@Service
public class ProductCacheService {

    private static final Logger log = LoggerFactory.getLogger(ProductCacheService.class);
    private static final String CACHE_PREFIX = "product:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);

    private final RedisTemplate<String, Object> redisTemplate;

    // Simulated database store for standalone PoC execution
    private final Map<String, Product> mockDatabase = new ConcurrentHashMap<>();

    public ProductCacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        mockDatabase.put("101", new Product("101", "Wireless Mechanical Keyboard", 4500.0));
        mockDatabase.put("102", new Product("102", "27-inch 4K Monitor", 28000.0));
    }

    /**
     * Reads from Redis first; falls back to DB on cache miss or Redis outage.
     */
    public Product getProductById(String id) {
        String cacheKey = CACHE_PREFIX + id;

        // Step 1: Attempt Cache Lookup (Protected against Redis downtime)
        try {
            Object cachedValue = redisTemplate.opsForValue().get(cacheKey);
            if (cachedValue instanceof Product product) {
                log.info("CACHE HIT for key: {}", cacheKey);
                return product;
            }
        } catch (Exception ex) {
            // Production safeguard: Log error and degrade gracefully to DB instead of failing the API
            log.warn("Redis unavailable during GET for key [{}]. Falling back to DB. Reason: {}", cacheKey, ex.getMessage());
        }

        // Step 2: Cache Miss -> Query Primary Database
        log.info("CACHE MISS for key: {}. Querying database...", cacheKey);
        Product dbProduct = simulateSlowDbQuery(id);

        // Step 3: Populate Cache with TTL for future requests
        if (dbProduct != null) {
            try {
                redisTemplate.opsForValue().set(cacheKey, dbProduct, CACHE_TTL);
                log.info("Populated Redis cache for key: {} with TTL: {} mins", cacheKey, CACHE_TTL.toMinutes());
            } catch (Exception ex) {
                log.warn("Failed to write key [{}] to Redis: {}", cacheKey, ex.getMessage());
            }
        }

        return dbProduct;
    }

    /**
     * Updates DB first, then evicts stale cache entry so next read fetches fresh state.
     */
    public Product updateProductPrice(String id, double newPrice) {
        Product existing = mockDatabase.get(id);
        if (existing == null) {
            throw new IllegalArgumentException("Product not found: " + id);
        }

        existing.setPrice(newPrice);
        mockDatabase.put(id, existing);

        // Evict stale cache entry immediately after DB commit
        String cacheKey = CACHE_PREFIX + id;
        try {
            redisTemplate.delete(cacheKey);
            log.info("Evicted stale cache key after DB update: {}", cacheKey);
        } catch (Exception ex) {
            log.warn("Failed to evict cache key [{}]: {}", cacheKey, ex.getMessage());
        }

        return existing;
    }

    private Product simulateSlowDbQuery(String id) {
        try {
            Thread.sleep(150); // Simulates realistic DB I/O latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return mockDatabase.get(id);
    }
}
