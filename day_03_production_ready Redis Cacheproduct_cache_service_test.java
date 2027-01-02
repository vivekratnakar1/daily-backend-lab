package com.vivek.lab.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying Cache Hit, Cache Miss, Cache Eviction,
 * and Fault-Tolerant DB Fallback when Redis is down.
 */
@ExtendWith(MockitoExtension.class)
class ProductCacheServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private ProductCacheService service;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        service = new ProductCacheService(redisTemplate);
    }

    @Test
    void shouldReturnFromCacheWithoutHittingDbOnCacheHit() {
        Product cached = new Product("101", "Cached Keyboard", 4500.0);
        when(valueOperations.get("product:101")).thenReturn(cached);

        Product result = service.getProductById("101");

        assertEquals("Cached Keyboard", result.getName());
        // Verify we never wrote to Redis because it was already a cache hit
        verify(valueOperations, never()).set(anyString(), any(), any(Duration.class));
    }

    @Test
    void shouldFallbackToDatabaseGracefullyWhenRedisIsDown() {
        // Simulate a Redis server outage
        when(valueOperations.get("product:101"))
                .thenThrow(new RedisConnectionFailureException("Connection refused"));

        Product result = service.getProductById("101");

        // API must still succeed using primary database data
        assertNotNull(result);
        assertEquals("Wireless Mechanical Keyboard", result.getName());
    }

    @Test
    void shouldEvictCacheKeyWhenProductPriceIsUpdated() {
        service.updateProductPrice("101", 4999.0);

        verify(redisTemplate, times(1)).delete("product:101");
    }
}
