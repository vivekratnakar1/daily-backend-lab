# Day 03: Production Redis Cache-Aside Pattern & Resilient DB Fallback

• Cache-Aside Read (GET /api/v1/cache/products/{id}): Checks product:{id} in Redis first. On a cache miss, it queries the DB (simulated 150ms delay) and stores the result in Redis with a 5-minute TTL.
• DB Fallback: Redis calls are wrapped in try-catch with a 500ms timeout. If Redis is down or throws a connection error, the service logs a warning and falls back to the DB instead of failing with a 500 error.
• Cache Eviction (PATCH /api/v1/cache/products/{id}/price): Updates the price in the DB first, then deletes the old Redis key so the next read gets fresh data.

## Problem Statement
Repeatedly querying a relational database for frequently accessed read data increases p95 latency and DB CPU load. However, naive caching fails when stale data isn't evicted or when a Redis outage crashes the entire API.

## Architecture & Production Safeguards
* **Cache-Aside (Lazy Loading)**: Checks `product:{id}` in Redis first; queries the database only on a cache miss and populates Redis with a **5-minute TTL**.
* **Graceful Degradation (Resilience)**: Wraps Redis operations in targeted `try-catch` blocks so a Redis timeout automatically falls back to the primary database instead of returning `500 Internal Server Error`.
* **Write-Through Eviction**: Updates the database first and immediately deletes (`DEL`) the stale cache key on `PATCH` updates.
* **Unit Tested (`JUnit 5 + Mockito`)**: Verifies cache hits, cache eviction, and simulated `RedisConnectionFailureException` recovery.
