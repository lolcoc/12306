package com.example.domain.ticket.constant;

/**
 * 票务系统常量类
 *
 * @author lifei
 * @date 2026/4/13
 */
public class TicketConstants {

    private TicketConstants() {
        throw new IllegalStateException("常量类不允许实例化");
    }

    // ========== 分布式锁配置 ==========

    /** 锁等待时间（秒） */
    public static final int LOCK_WAIT_TIME_SECONDS = 5;

    /** 锁持有时间（秒） */
    public static final int LOCK_LEASE_TIME_SECONDS = 30;

    /** 锁重试等待时间（毫秒） */
    public static final int LOCK_RETRY_WAIT_MILLIS = 100;

    /** 锁重试随机时间范围（毫秒） */
    public static final int LOCK_RETRY_RANDOM_RANGE_MILLIS = 200;

    // ========== 限流配置 ==========

    /** 限流窗口大小（秒） */
    public static final int RATE_LIMIT_WINDOW_SECONDS = 1;

    /** 限流阈值（每秒请求数） */
    public static final int RATE_LIMIT_THRESHOLD = 3;

    // ========== 缓存配置 ==========

    /** L1 本地缓存最大容量 */
    public static final long L1_CACHE_MAX_SIZE = 5000;

    /** L1 缓存过期时间（分钟） */
    public static final long L1_CACHE_EXPIRE_MINUTES = 5;

    /** L2 Redis 缓存最小过期时间（秒） */
    public static final int L2_CACHE_MIN_EXPIRE_SECONDS = 1800;

    /** L2 Redis 缓存最大过期时间随机增量（秒） */
    public static final int L2_CACHE_MAX_RANDOM_EXPIRE_SECONDS = 600;

    /** 空值缓存过期时间（分钟） */
    public static final long NULL_CACHE_EXPIRE_MINUTES = 5;

    // ========== 订单状态 ==========

    /** 待支付 */
    public static final int ORDER_STATUS_PENDING = 1;

    /** 已支付 */
    public static final int ORDER_STATUS_PAID = 2;

    /** 已取消 */
    public static final int ORDER_STATUS_CANCELLED = 3;

    /** 已完成 */
    public static final int ORDER_STATUS_COMPLETED = 4;

    // ========== 用户状态 ==========

    /** 用户正常状态 */
    public static final int USER_STATUS_NORMAL = 1;

    /** 用户禁用状态 */
    public static final int USER_STATUS_DISABLED = 0;

    // ========== Token 配置 ==========

    /** Token 有效期（小时） */
    public static final long TOKEN_EXPIRE_HOURS = 24;

    /** Token 有效期（秒） */
    public static final long TOKEN_EXPIRE_SECONDS = TOKEN_EXPIRE_HOURS * 3600;

    // ========== 订单限制 ==========

    /** 单个订单最大乘客数 */
    public static final int MAX_PASSENGERS_PER_ORDER = 5;

    // ========== 布隆过滤器配置 ==========

    /** 布隆过滤器预期元素数量 */
    public static final long BLOOM_FILTER_EXPECTED_INSERTIONS = 1000000L;

    /** 布隆过滤器误判率 */
    public static final double BLOOM_FILTER_FALSE_POSITIVE_RATE = 0.03;
}
