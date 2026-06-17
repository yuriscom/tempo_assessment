# SimpleCache Review Remarks

Review of `SimpleCache.java` for production use under high concurrency (thousands of reads/sec, hundreds of writes/sec, tens of concurrent threads).

1. **Expired elements are never cleaned up**
The expiration is set, but the expired elements never get cleaned up. The map will only grow in memory causing a memory leak.
Not even a lazy delete on read, which would be better than nothing.
Best Solution: Background eviction job. As an implementation option, use a time-ordered structure like PriorityQueue or DelayQueue for scanning efficiency.

2. **`size()` does not reflect active entries**
Stemmed from the #1 - cache.size() will not reflect the actual size of active entries.

3. **`get()` is not atomic**
GET method uses get and check which is not an atomic procedure, prone to race conditions, e.g.: another thread may update or remove the same key between those steps.
Suggestions:
* cache.compute(key, (k, entry) -> isValid(entry) ? entry : null) // becomes atomic
* Get + Check extracted to a synchronized method // thread safe, but less efficient as it will block the other threads reads

4. **Key equality / hash code dependency**
`ConcurrentHashMap` requires keys with consistent `equals()` and `hashCode()`. The unbounded generic `K` does not enforce this, so a misuse can cause lost entries or duplicates.  

5. **TTL is hardcoded**
The ttl is hardcoded inside the class. I would suggest making it configurable through the constructor.

6. **`System.currentTimeMillis()` depends on the system clock**
The implementation uses System.currentTimeMillis, which depends on the system clock.
If the system time changes, the expiration logic may behave unexpectedly. For measuring elapsed time, System.nanoTime() is usually safer.
