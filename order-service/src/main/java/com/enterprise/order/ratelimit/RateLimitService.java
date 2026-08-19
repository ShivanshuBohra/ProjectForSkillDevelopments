package com.enterprise.order.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<String, Bucket>();

    public boolean allow(String key) {
        Bucket bucket = buckets.computeIfAbsent(key, new java.util.function.Function<String, Bucket>() {
            @Override
            public Bucket apply(String s) {
                Bandwidth limit = Bandwidth.classic(100, Refill.greedy(100, Duration.ofMinutes(1)));
                return Bucket4j.builder().addLimit(limit).build();
            }
        });
        return bucket.tryConsume(1);
    }
}
