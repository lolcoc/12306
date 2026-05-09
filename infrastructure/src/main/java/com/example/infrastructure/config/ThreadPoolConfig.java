package com.example.infrastructure.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.jvm.ExecutorServiceMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置类
 * <p>
 * 为不同业务场景提供专用的线程池：
 * - 抢票业务：CPU 密集型，使用 CPU*2 核心数
 * - 缓存重建：IO 密集型，使用较多线程
 * - 异步通知：高并发场景，大队列容量
 * - 并行查询：快速响应，拒绝策略终止
 * </p>
 *
 * @author lifei
 * @date 2026/3/17
 */
@Slf4j
@Configuration
@EnableAsync
@RequiredArgsConstructor
public class ThreadPoolConfig {

    private final MeterRegistry meterRegistry;

    /**
     * 抢票业务线程池（CPU 密集型）
     */
    @Bean("grabTicketExecutor")
    @Primary
    public Executor grabTicketExecutor() {
        int cpuCores = Runtime.getRuntime().availableProcessors();

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(cpuCores * 2);
        executor.setMaxPoolSize(cpuCores * 4);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("grab-ticket-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();

        ExecutorServiceMetrics.monitor(meterRegistry, executor.getThreadPoolExecutor(),
                "grab.ticket.executor");

        log.info("抢票线程池初始化完成，核心线程数：{}", cpuCores * 2);
        return executor;
    }

    /**
     * 缓存重建线程池（IO 密集型）
     */
    @Bean("cacheRebuildExecutor")
    public Executor cacheRebuildExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("cache-rebuild-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.initialize();

        ExecutorServiceMetrics.monitor(meterRegistry, executor.getThreadPoolExecutor(),
                "cache.rebuild.executor");

        log.info("缓存重建线程池初始化完成");
        return executor;
    }

    /**
     * 异步通知线程池
     */
    @Bean("notifyExecutor")
    public Executor notifyExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(15);
        executor.setMaxPoolSize(30);
        executor.setQueueCapacity(2000);
        executor.setThreadNamePrefix("async-notify-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();

        ExecutorServiceMetrics.monitor(meterRegistry, executor.getThreadPoolExecutor(),
                "notify.executor");

        log.info("异步通知线程池初始化完成");
        return executor;
    }

    /**
     * 并行查询线程池
     */
    @Bean("queryExecutor")
    public Executor queryExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(40);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("parallel-query-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.initialize();

        ExecutorServiceMetrics.monitor(meterRegistry, executor.getThreadPoolExecutor(),
                "query.executor");

        log.info("并行查询线程池初始化完成");
        return executor;
    }
}
