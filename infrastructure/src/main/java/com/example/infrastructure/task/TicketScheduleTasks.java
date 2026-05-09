package com.example.infrastructure.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.domain.ticket.repository.TrainTicketRepository;
import com.example.infrastructure.order.mapper.OrderMapper;
import com.example.infrastructure.order.po.OrderPO;
import com.example.infrastructure.ticket.cache.TrainTicketCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TicketScheduleTasks {

    private final OrderMapper orderMapper;
    private final TrainTicketRepository ticketRepository;
    private final TrainTicketCache ticketCache;

    @Qualifier("cacheRebuildExecutor")
    private final Executor cacheExecutor;

    /**
     * 定时清理超时订单（每 5 分钟执行）
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void cleanExpiredOrders() {
        log.info("开始清理超时订单...");

        // 异步执行，不阻塞调度线程
        CompletableFuture.runAsync(() -> {
            try {
                LocalDateTime expireTime = LocalDateTime.now().minusMinutes(30);

                LambdaQueryWrapper<OrderPO> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(OrderPO::getStatus, 1) // 待支付
                        .lt(OrderPO::getCreateTime, expireTime);

                List<OrderPO> expiredOrders = orderMapper.selectList(wrapper);

                int successCount = 0;
                for (OrderPO order : expiredOrders) {
                    try {
                        // 恢复库存
                        ticketRepository.increaseSeat(order.getTicketId(), order.getSeatType(), 1);

                        // 更新订单状态
                        order.setStatus(3); // 已取消
                        order.setCancelTime(LocalDateTime.now());
                        orderMapper.updateById(order);

                        // 清理缓存
                        ticketCache.evictCache(order.getTicketId());

                        successCount++;

                    } catch (Exception e) {
                        log.error("清理订单失败：orderId={}", order.getId(), e);
                    }
                }

                log.info("超时订单清理完成，共取消 {} 个订单", successCount);

            } catch (Exception e) {
                log.error("清理超时订单异常", e);
            }
        }, cacheExecutor);
    }

    /**
     * 预加热热门车次缓存（每天凌晨 5 点）
     */
    @Scheduled(cron = "0 0 5 * * ?")
    public void preloadHotTickets() {
        log.info("开始预加热热门车次缓存...");

        CompletableFuture.runAsync(() -> {
            try {
                // 模拟热门车次（实际可从 Redis 统计中获取）
                List<Long> hotTicketIds = List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);

                ticketCache.preloadCache(hotTicketIds);

                log.info("热门车次缓存预热完成，共处理 {} 个车次", hotTicketIds.size());

            } catch (Exception e) {
                log.error("缓存预热失败", e);
            }
        }, cacheExecutor);
    }
}
