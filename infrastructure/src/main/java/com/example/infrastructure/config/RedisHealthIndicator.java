package com.example.infrastructure.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis 健康检查指示器
 *
 * @author lifei
 * @date 2026/4/13
 */
@Component
@RequiredArgsConstructor
public class RedisHealthIndicator implements HealthIndicator {

    private final StringRedisTemplate redisTemplate;

    @Override
    public Health health() {
        try {
            Boolean result = redisTemplate.hasKey("health:check");
            if (result != null || redisTemplate.getConnectionFactory() != null) {
                return Health.up()
                        .withDetail("redis", "connected")
                        .withDetail("status", "healthy")
                        .build();
            }
        } catch (Exception e) {
            return Health.down()
                    .withDetail("redis", "disconnected")
                    .withDetail("error", e.getMessage())
                    .build();
        }
        return Health.down().withDetail("redis", "unknown").build();
    }
}
