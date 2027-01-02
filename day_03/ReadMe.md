# Day 03: Production Redis Cache-Aside Pattern & Resilient DB Fallback

## Problem Statement
Repeatedly querying a relational database for frequently accessed read data increases p95 latency and DB CPU load. However, naive caching fails when stale data isn't evicted or when a Redis outage crashes the entire API.

## Architecture & Production Safeguards
* **Cache-Aside (Lazy Loading)**: Checks `product:{id}` in Redis first; queries the database only on a cache miss and populates Redis with a **5-minute TTL**.
* **Graceful Degradation (Resilience)**: Wraps Redis operations in targeted `try-catch` blocks so a Redis timeout automatically falls back to the primary database instead of returning `500 Internal Server Error`.
* **Write-Through Eviction**: Updates the database first and immediately deletes (`DEL`) the stale cache key on `PATCH` updates.
* **Unit Tested (`JUnit 5 + Mockito`)**: Verifies cache hits, cache eviction, and simulated `RedisConnectionFailureException` recovery.
