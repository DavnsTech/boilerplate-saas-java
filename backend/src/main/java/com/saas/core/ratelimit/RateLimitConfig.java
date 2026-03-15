package com.saas.core.ratelimit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Component
public class RateLimitConfig {

    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterAccess(Duration.ofMinutes(5))
            .build();

    private static final int DEFAULT_CAPACITY = 100;
    private static final int DEFAULT_REFILL_TOKENS = 100;
    private static final Duration DEFAULT_REFILL_DURATION = Duration.ofMinutes(1);

    public Bucket resolveBucket(String key) {
        return buckets.get(key, this::createBucket);
    }

    private Bucket createBucket(String key) {
        Bandwidth limit = Bandwidth.classic(DEFAULT_CAPACITY,
                Refill.greedy(DEFAULT_REFILL_TOKENS, DEFAULT_REFILL_DURATION));
        return Bucket.builder().addLimit(limit).build();
    }

    public Bucket resolveBucket(String key, int capacity, int refillTokens, Duration refillDuration) {
        return buckets.get(key, k -> {
            Bandwidth limit = Bandwidth.classic(capacity,
                    Refill.greedy(refillTokens, refillDuration));
            return Bucket.builder().addLimit(limit).build();
        });
    }

    public void clearBucket(String key) {
        buckets.invalidate(key);
    }
}
