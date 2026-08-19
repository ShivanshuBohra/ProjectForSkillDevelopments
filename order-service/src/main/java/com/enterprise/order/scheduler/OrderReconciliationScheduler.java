package com.enterprise.order.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class OrderReconciliationScheduler {

    private static final Logger log = LoggerFactory.getLogger(OrderReconciliationScheduler.class);
    private static final String LOCK_KEY = "scheduler:reconcile:lock";
    private final StringRedisTemplate redisTemplate;

    public OrderReconciliationScheduler(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Scheduled(cron = "0 */5 * * * *")
    public void reconcile() {
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(LOCK_KEY, "1", Duration.ofMinutes(4));
        if (Boolean.FALSE.equals(locked)) {
            return;
        }
        try {
            log.info("Running reconciliation job");
        } finally {
            redisTemplate.delete(LOCK_KEY);
        }
    }
}
