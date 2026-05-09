package com.example.infrastructure.ticket.cache;

import cn.hutool.json.JSONUtil;
import com.example.common.util.BeanConvertUtil;
import com.example.domain.ticket.entity.TrainTicket;
import com.example.infrastructure.config.BusinessMetrics;
import com.example.infrastructure.ticket.mapper.TrainTicketMapper;
import com.example.infrastructure.ticket.po.TrainTicketPO;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 火车票多级缓存管理器
 * <p>
 * 提供三级缓存架构：
 * <ul>
 *   <li>L1: Caffeine 本地缓存（5分钟过期，最大5000条）</li>
 *   <li>L2: Redis 分布式缓存（30-35分钟随机过期）</li>
 *   <li>L3: MySQL 数据库（持久化存储）</li>
 * </ul>
 * </p>
 * <p>
 * 核心特性：
 * <ul>
 *   <li>使用布隆过滤器防止缓存穿透</li>
 *   <li>使用分布式锁（Redisson）防止缓存击穿</li>
 *   <li>随机过期时间防止缓存雪崩</li>
 *   <li>空值缓存处理无效查询</li>
 *   <li>支持缓存预热和手动失效</li>
 *   <li>集成业务指标监控（BusinessMetrics）</li>
 * </ul>
 * </p>
 *
 * @author lifei
 * @date 2026/3/17
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TrainTicketCache {

    /**
     * Redis 字符串操作模板，用于 L2 分布式缓存
     */
    private final StringRedisTemplate redisTemplate;

    /**
     * Redisson 客户端，提供分布式锁和布隆过滤器功能
     */
    private final RedissonClient redissonClient;

    /**
     * 火车票数据访问层，用于从数据库查询数据
     */
    private final TrainTicketMapper trainTicketMapper;

    /**
     * 业务指标记录器，用于统计缓存命中率等性能指标
     */
    private final BusinessMetrics businessMetrics;

    /**
     * L1 本地缓存：基于 Caffeine 实现
     * <ul>
     *   <li>最大容量：5000 条记录</li>
     *   <li>过期策略：写入后 5 分钟自动过期</li>
     *   <li>适用场景：高频访问的热点数据</li>
     * </ul>
     */
    private final Cache<Long, TrainTicket> localCache = Caffeine.newBuilder()
            .maximumSize(5000)
            .expireAfterWrite(Duration.ofMinutes(5))
            .build();

    /**
     * 布隆过滤器：用于判断车次是否存在，防止缓存穿透
     * <p>
     * 名称：train:bloom<br>
     * 预期插入量：1,000,000<br>
     * 误判率：3%
     * </p>
     */
    private RBloomFilter<String> bloomFilter;

    /**
     * 组件初始化方法，在 Spring 容器启动时自动执行
     * <p>
     * 主要任务：
     * <ol>
     *   <li>初始化布隆过滤器，设置预期容量和误判率</li>
     *   <li>从数据库加载所有车次号并添加到布隆过滤器</li>
     *   <li>记录初始化日志，便于排查问题</li>
     * </ol>
     * </p>
     *
     * @throws Exception 初始化失败时抛出异常（会被捕获并记录日志）
     */
    @PostConstruct
    public void init() {
        try {
            // 获取布隆过滤器实例并初始化
            bloomFilter = redissonClient.getBloomFilter("train:bloom");
            bloomFilter.tryInit(1000000L, 0.03);

            // 从数据库加载所有车次号到布隆过滤器
            List<TrainTicketPO> allTickets = trainTicketMapper.selectList(null);
            if (allTickets != null && !allTickets.isEmpty()) {
                List<String> trainNumbers = allTickets.stream()
                        .map(TrainTicketPO::getTrainNumber)
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList());

                trainNumbers.forEach(bloomFilter::add);
                log.info("布隆过滤器初始化完成，共加载 {} 个车次", trainNumbers.size());
            } else {
                log.info("布隆过滤器初始化完成，暂无车次数据");
            }

        } catch (Exception e) {
            log.error("布隆过滤器初始化失败", e);
        }
    }

    /**
     * 获取火车票信息（三级缓存查询）
     * <p>
     * 查询流程：
     * <ol>
     *   <li>先查 L1 本地缓存（Caffeine），命中则直接返回</li>
     *   <li>L1 未命中则查 L2 Redis 缓存，命中则回填 L1 后返回</li>
     *   <li>L2 未命中则通过分布式锁查询数据库，并回填两级缓存</li>
     * </ol>
     * </p>
     *
     * @param id 火车票 ID
     * @return 火车票信息，不存在则返回 null
     */
    public TrainTicket getTicket(Long id) {
        // 第一级：查询本地缓存
        TrainTicket ticket = localCache.getIfPresent(id);
        if (ticket != null) {
            log.debug("[L1 缓存命中] id={}", id);
            businessMetrics.recordCacheHit("L1", true);
            return ticket;
        }
        businessMetrics.recordCacheHit("L1", false);

        // 第二级：查询 Redis 分布式缓存
        String key = "ticket:" + id;
        String json = redisTemplate.opsForValue().get(key);

        if (json != null) {
            // 处理空值缓存（防止缓存穿透）
            if ("{}".equals(json)) {
                log.debug("[缓存空值] id={}", id);
                businessMetrics.recordCacheHit("L2", false);
                return null;
            }

            // 解析 JSON 并回填 L1 缓存
            ticket = JSONUtil.toBean(json, TrainTicket.class);
            localCache.put(id, ticket);
            log.debug("[L2 缓存命中] id={}", id);
            businessMetrics.recordCacheHit("L2", true);
            return ticket;
        }
        businessMetrics.recordCacheHit("L2", false);

        // 第三级：使用分布式锁查询数据库
        return getTicketWithMutexLock(id, key);
    }

    /**
     * 使用分布式锁防止缓存击穿
     * <p>
     * 当多个线程同时查询一个不存在的缓存 key 时，
     * 通过分布式锁确保只有一个线程查询数据库，其他线程等待后重试。
     * </p>
     * <p>
     * 锁策略：
     * <ul>
     *   <li>等待时间：最多 3 秒</li>
     *   <li>持有时间：最多 10 秒（自动释放）</li>
     *   <li>双重检查：获取锁后再次检查缓存，避免重复查询</li>
     *   <li>重试机制：未获取锁的线程休眠 100-300ms 后递归重试</li>
     * </ul>
     * </p>
     *
     * @param id  火车票 ID
     * @param key Redis 缓存键
     * @return 火车票信息，不存在则返回 null
     * @throws RuntimeException 获取锁失败或线程被中断时抛出
     */
    private TrainTicket getTicketWithMutexLock(Long id, String key) {
        RLock lock = redissonClient.getLock("lock:ticket:" + id);
        boolean locked = false;

        try {
            // 尝试获取锁，最多等待 3 秒，锁持有时间 10 秒
            locked = lock.tryLock(3, 10, TimeUnit.SECONDS);

            if (locked) {
                // 双重检查缓存（其他线程可能已重建）
                String cached = redisTemplate.opsForValue().get(key);
                if (cached != null) {
                    if ("{}".equals(cached)) return null;

                    TrainTicket ticket = JSONUtil.toBean(cached, TrainTicket.class);
                    localCache.put(id, ticket);
                    return ticket;
                }

                // 查询数据库并缓存
                return queryFromDatabaseAndCache(id, key);

            } else {
                // 未获取到锁，休眠后重试（随机时间减少竞争）
                Thread.sleep(100 + new Random().nextInt(200));
                return getTicket(id); // 递归重试
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取分布式锁被中断：id={}", id, e);
            throw new RuntimeException("获取锁失败", e);
        } finally {
            if (locked) {
                lock.unlock();
            }
        }
    }

    /**
     * 从数据库查询并缓存结果到 L1 和 L2 缓存
     * <p>
     * 缓存策略：
     * <ul>
     *   <li>数据存在：写入 Redis（30-35分钟随机过期）+ 写入 Caffeine</li>
     *   <li>数据不存在：写入空值 "{}" 到 Redis（5分钟过期），防止缓存穿透</li>
     * </ul>
     * </p>
     * <p>
     * 随机过期时间（1800-2400秒）可有效防止缓存雪崩问题
     * </p>
     *
     * @param id  火车票 ID
     * @param key Redis 缓存键
     * @return 火车票信息，不存在则返回 null
     */
    private TrainTicket queryFromDatabaseAndCache(Long id, String key) {
        log.debug("[查询数据库] id={}", id);
        businessMetrics.recordCacheHit("L3", false);

        TrainTicketPO ticketPO = trainTicketMapper.selectById(id);

        if (ticketPO == null) {
            // 缓存空值，防止频繁查询不存在的数据
            redisTemplate.opsForValue().set(key, "{}", 5, TimeUnit.MINUTES);
            return null;
        }

        // 转换 PO 为领域实体
        TrainTicket ticket = BeanConvertUtil.convert(ticketPO, TrainTicket.class);

        // 设置随机过期时间（30-35分钟），防止缓存雪崩
        int expireSeconds = 1800 + new Random().nextInt(600);
        redisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(ticket), expireSeconds, TimeUnit.SECONDS);

        // 回填 L1 本地缓存
        localCache.put(id, ticket);

        businessMetrics.recordCacheHit("L3", true);
        return ticket;
    }

    /**
     * 删除指定 ID 的缓存（数据更新时调用）
     * <p>
     * 同时清除 L1 本地缓存和 L2 Redis 缓存，保证数据一致性
     * </p>
     *
     * @param id 火车票 ID
     */
    public void evictCache(Long id) {
        localCache.invalidate(id);
        redisTemplate.delete("ticket:" + id);
        log.debug("删除缓存：id={}", id);
    }

    /**
     * 批量预热缓存（系统启动或高峰期前使用）
     * <p>
     * 使用并行流并发加载多个车票数据到缓存中，提升后续查询性能。
     * 单个预热失败不影响其他数据的预热。
     * </p>
     *
     * @param ticketIds 需要预热的车票 ID 列表
     */
    public void preloadCache(List<Long> ticketIds) {
        log.info("开始预热缓存，数量：{}", ticketIds.size());

        ticketIds.parallelStream().forEach(id -> {
            try {
                getTicket(id);
            } catch (Exception e) {
                log.error("预热缓存失败：id={}", id, e);
            }
        });

        log.info("缓存预热完成");
    }

    /**
     * 使用布隆过滤器检查车次是否可能存在
     * <p>
     * 布隆过滤器特性：
     * <ul>
     *   <li>返回 false：车次一定不存在（可拦截无效请求）</li>
     *   <li>返回 true：车次可能存在（存在 3% 误判率）</li>
     * </ul>
     * </p>
     * <p>
     * 适用场景：快速判断车次号是否有效，防止恶意查询不存在的车次
     * </p>
     *
     * @param trainNumber 车次号（如 "G1001"）
     * @return true-可能存在，false-一定不存在
     */
    public boolean mayExist(String trainNumber) {
        if (bloomFilter == null) {
            return true; // 布隆过滤器未初始化时，默认可能存在
        }
        return bloomFilter.contains(trainNumber);
    }
}
