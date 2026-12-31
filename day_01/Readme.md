# Day 01: HashMap vs ConcurrentHashMap Concurrency POC

## Key Observations
1. **Lost Updates:** `HashMap.put()` is non-atomic. Concurrent writes can cause bucket collisions to overwrite each other or lose entries during array resizing.
2. **Thread Safety (Java 8+):** `ConcurrentHashMap` avoids locking the entire map. It uses **CAS (Compare-And-Swap)** for empty buckets and fine-grained **`synchronized` locks on the head node** of a bucket during collisions.
3. **Iterator Behavior:** `HashMap` uses a fail-fast iterator (`modCount` check), throwing `ConcurrentModificationException`. `ConcurrentHashMap` provides a weakly consistent iterator that reflects updates without failing.
