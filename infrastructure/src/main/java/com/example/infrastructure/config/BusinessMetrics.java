package com.example.infrastructure.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 业务指标监控类
 * <p>
 * 记录关键业务指标，用于 Prometheus + Grafana 监控：
 * - 抢票成功率/失败率
 * - 缓存命中率
 * - 订单创建数量
 * - 用户登录次数
 * </p>
 *
 * @author lifei
 * @date 2026/4/13
 */
@Component
@RequiredArgsConstructor
public class BusinessMetrics {

    private final MeterRegistry meterRegistry;

    // ========== 抢票指标 ==========

    /**
     * 记录抢票成功
     */
    public void recordGrabSuccess() {
        Counter.builder("ticket.grab.total")
                .tag("result", "success")
                .register(meterRegistry)
                .increment();
    }

    /**
     * 记录抢票失败
     *
     * @param reason 失败原因（库存不足、锁超时等）
     */
    public void recordGrabFailure(String reason) {
        Counter.builder("ticket.grab.total")
                .tag("result", "failure")
                .tag("reason", reason)
                .register(meterRegistry)
                .increment();
    }

    // ========== 缓存指标 ==========

    /**
     * 记录缓存命中情况
     *
     * @param cacheLevel 缓存层级（L1/L2/L3）
     * @param hit 是否命中
     */
    public void recordCacheHit(String cacheLevel, boolean hit) {
        Counter.builder("cache.hit.total")
                .tag("level", cacheLevel)
                .tag("result", hit ? "hit" : "miss")
                .register(meterRegistry)
                .increment();
    }

    // ========== 订单指标 ==========

    /**
     * 记录订单创建
     *
     * @param status 订单状态
     */
    public void recordOrderCreated(String status) {
        Counter.builder("order.created.total")
                .tag("status", status)
                .register(meterRegistry)
                .increment();
    }

    // ========== 用户认证指标 ==========

    /**
     * 记录用户登录
     *
     * @param success 是否成功
     */
    public void recordLogin(boolean success) {
        Counter.builder("auth.login.total")
                .tag("result", success ? "success" : "failure")
                .register(meterRegistry)
                .increment();
    }

    /**
     * 记录限流触发
     *
     * @param userId 用户ID
     */
    public void recordRateLimit(String userId) {
        Counter.builder("rate.limit.total")
                .tag("user", userId)
                .register(meterRegistry)
                .increment();
    }
}

