package com.example.application.ticket.service;

import com.example.common.enums.ErrorCode;
import com.example.common.exception.BusinessException;
import com.example.domain.order.entity.Order;
import com.example.domain.order.repository.OrderRepository;
import com.example.domain.order.entity.OrderPassenger;
import com.example.domain.passenger.entity.Passenger;
import com.example.domain.passenger.repository.PassengerRepository;
import com.example.domain.ticket.constant.TicketConstants;
import com.example.domain.ticket.entity.TrainTicket;
import com.example.domain.ticket.repository.TrainTicketRepository;
import com.example.domain.ticket.service.TicketGrabService;
import com.example.domain.ticket.vo.GrabTicketRequest;
import com.example.infrastructure.config.BusinessMetrics;
import com.example.infrastructure.ticket.cache.TrainTicketCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 抢票服务实现类
 * <p>
 * 基于 Redis 分布式锁 + 缓存优化实现高并发抢票功能：
 * - 使用 Redisson 实现分布式锁，保证库存扣减的原子性
 * - 多线程并行查询可用余票，提升查询效率
 * - 异步发送通知和清理缓存，不阻塞主流程
 * - 完善的异常处理和日志记录
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TicketGrabServiceImpl implements TicketGrabService {

    private final TrainTicketRepository ticketRepository;
    private final PassengerRepository passengerRepository;
    private final OrderRepository orderRepository;
    private final RedissonClient redissonClient;
    private final TrainTicketCache ticketCache;
    private final BusinessMetrics businessMetrics;
    /**
     * 通知线程池（用于异步发送短信、邮件等通知）
     */
    @Qualifier("notifyExecutor")
    private final Executor notifyExecutor;

    /**
     * 缓存重建线程池（用于异步清理和更新缓存）
     */
    @Qualifier("cacheRebuildExecutor")
    private final Executor cacheExecutor;

    @Override
    public Order grabTicket(GrabTicketRequest request, String userId) {
        String lockKey = "lock:grab:" + request.getTrainNumber() + ":"
                + request.getFromStation() + ":" + request.getToStation() + ":"
                + request.getDepartDate();

        RLock lock = redissonClient.getLock(lockKey);
        boolean locked = false;

        try {
            locked = lock.tryLock(TicketConstants.LOCK_WAIT_TIME_SECONDS,
                    TicketConstants.LOCK_LEASE_TIME_SECONDS, TimeUnit.SECONDS);

            if (!locked) {
                log.warn("抢票失败，获取锁超时：key={}", lockKey);
                businessMetrics.recordGrabFailure("lock_timeout");
                throw new BusinessException(ErrorCode.TICKET_GRAB_FAILED.getCode(),
                        "抢票人数过多，请稍后重试");
            }

            List<Long> passengerIds = request.getPassengerIds();

            if (passengerIds.size() > TicketConstants.MAX_PASSENGERS_PER_ORDER) {
                throw new BusinessException("单个订单最多支持" +
                        TicketConstants.MAX_PASSENGERS_PER_ORDER + "人");
            }

            Integer passengerCount = passengerIds.size();

            Long ticketId = findAvailableTicket(request);
            if (ticketId == null) {
                businessMetrics.recordGrabFailure("sold_out");
                throw new BusinessException(ErrorCode.TICKET_SOLD_OUT.getCode(),
                        ErrorCode.TICKET_SOLD_OUT.getMessage());
            }

            boolean success = ticketRepository.decreaseSeat(ticketId,
                    request.getSeatType(), passengerCount);

            if (!success) {
                businessMetrics.recordGrabFailure("stock_insufficient");
                throw new BusinessException(ErrorCode.TICKET_SOLD_OUT.getCode(),
                        ErrorCode.TICKET_SOLD_OUT.getMessage());
            }

            Order order = createOrder(ticketId, request, userId, passengerIds);
            Order savedOrder = orderRepository.save(order);

            businessMetrics.recordGrabSuccess();
            businessMetrics.recordOrderCreated(String.valueOf(savedOrder.getStatus()));

            asyncSendNotifications(savedOrder);

            asyncEvictCache(ticketId);

            return savedOrder;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("抢票被中断：userId={}, request={}", userId, request, e);
            businessMetrics.recordGrabFailure("interrupted");
            throw new BusinessException(ErrorCode.TICKET_GRAB_FAILED.getCode(),
                    "抢票失败：" + e.getMessage());
        } finally {
            if (locked) {
                try {
                    lock.forceUnlock();
                } catch (Exception e) {
                    log.error("释放锁失败：key={}", lockKey, e);
                }
            }
        }
    }

    @Override
    public void cancelGrab(String orderId) {
        Order order = orderRepository.findByOrderNo(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND.getCode(),
                        ErrorCode.ORDER_NOT_FOUND.getMessage()));

        if (order.getStatus() == 3) {
            throw new BusinessException(ErrorCode.ORDER_CANCELLED.getCode(),
                    ErrorCode.ORDER_CANCELLED.getMessage());
        }

        // 恢复库存
        ticketRepository.increaseSeat(order.getTicketId(), order.getSeatType(),
                order.getPassengers().size());

        orderRepository.updateStatus(order.getId(), 3);

        log.info("取消抢票成功：orderId={}", orderId);
    }

    @Override
    public boolean checkInventory(String trainNumber, String fromStation, String toStation,
                                  String seatType, Integer count) {
        if (count == null || count <= 0) {
            return false;
        }

        var tickets = ticketRepository.findByRouteAndDate(fromStation, toStation,
                java.time.LocalDate.now());

        return tickets.stream()
                .filter(ticket -> ticket.getTrainNumber().equals(trainNumber))
                .filter(ticket -> seatType.equals(ticket.getSeatType()))
                .anyMatch(ticket -> ticket.getAvailableSeats() != null &&
                        ticket.getAvailableSeats() >= count);
    }

    /**
     * 查询可用余票（优化版：并行查询 + 缓存）
     *
     * @param request 抢票请求
     * @return 可用的车票 ID，无票返回 null
     */
    private Long findAvailableTicket(GrabTicketRequest request) {
        var tickets = ticketRepository.findByRouteAndDate(
                request.getFromStation(),
                request.getToStation(),
                request.getDepartDate()
        );

        // 并行过滤有票的车次
        return tickets.parallelStream()
                .filter(ticket -> ticket.getTrainNumber().equals(request.getTrainNumber()))
                .filter(ticket -> {
                    // 使用缓存查询余票
                    TrainTicket cachedTicket = ticketCache.getTicket(ticket.getId());
                    return cachedTicket != null && cachedTicket.getAvailableSeats() >= request.getPassengerIds().size();
                })
                .findFirst()
                .map(TrainTicket::getId)
                .orElse(null);
    }

    /**
     * 创建订单
     *
     * @param ticketId 车票 ID
     * @param request 抢票请求
     * @param userId 用户 ID
     * @param passengerIds 乘客 ID 列表
     * @return 订单对象
     */
    private Order createOrder(Long ticketId, GrabTicketRequest request,
                              String userId, List<Long> passengerIds) {
        TrainTicket ticket = ticketCache.getTicket(ticketId);
        if (ticket == null) {
            throw new BusinessException(ErrorCode.TICKET_NOT_FOUND.getCode(),
                    ErrorCode.TICKET_NOT_FOUND.getMessage());
        }

        List<OrderPassenger> passengers = passengerIds.stream()
                .map(id -> {
                    Passenger p = passengerRepository.findById(id)
                            .orElseThrow(() -> new BusinessException(ErrorCode.PASSENGER_NOT_FOUND.getCode(),
                                    ErrorCode.PASSENGER_NOT_FOUND.getMessage()));
                    return OrderPassenger.builder()
                            .passengerId(p.getId())
                            .passengerName(p.getPassengerName())
                            .idType(p.getIdType())
                            .idNumber(p.getIdNumber())
                            .price(ticket.getPrice())
                            .build();
                })
                .collect(Collectors.toList());

        BigDecimal totalPrice = ticket.getPrice().multiply(BigDecimal.valueOf(passengers.size()));

        return Order.builder()
                .orderNo(UUID.randomUUID().toString().replace("-", ""))
                .userId(Long.parseLong(userId))
                .ticketId(ticketId)
                .trainNumber(ticket.getTrainNumber())
                .fromStation(ticket.getFromStation())
                .toStation(ticket.getToStation())
                .departTime(ticket.getDepartTime())
                .seatType(request.getSeatType())
                .totalPrice(totalPrice)
                .status(1)
                .passengers(passengers)
                .createTime(LocalDateTime.now())
                .build();
    }

    /**
     * 异步发送通知
     * <p>
     * 使用独立线程池发送短信、邮件等通知，不阻塞主流程
     * </p>
     *
     * @param order 订单对象
     */
    private void asyncSendNotifications(Order order) {
        notifyExecutor.execute(() -> {
            try {
                // 发送短信通知
                sendSmsNotification(order);

                // 发送邮件确认
                sendEmailConfirmation(order);

                // 发送 MQ 消息（解耦下游系统）
                // rocketMQTemplate.send("TOPIC_ORDER_CREATED", order);

                log.info("订单通知发送成功：orderId={}", order.getId());

            } catch (Exception e) {
                log.error("发送通知失败：orderId={}", order.getId(), e);
                // 不抛出异常，不影响主流程
            }
        });
    }

    /**
     * 异步清理缓存
     * <p>
     * 使用缓存重建线程池异步清理和更新缓存，避免影响下次查询
     * </p>
     *
     * @param ticketId 车票 ID
     */
    private void asyncEvictCache(Long ticketId) {
        cacheExecutor.execute(() -> {
            try {
                ticketCache.evictCache(ticketId);
            } catch (Exception e) {
                log.error("清理缓存失败：ticketId={}", ticketId, e);
            }
        });
    }

    private void sendSmsNotification(Order order) {
        log.info("发送短信通知：orderNo={}, userId={}", order.getOrderNo(), order.getUserId());
        // 调用短信服务 API
    }

    private void sendEmailConfirmation(Order order) {
        log.info("发送邮件确认：orderNo={}", order.getOrderNo());
        // 调用邮件服务 API
    }
}