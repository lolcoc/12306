package com.example.application.ticket.service;

import com.example.domain.order.entity.Order;
import com.example.domain.order.repository.OrderRepository;
import com.example.domain.ticket.entity.TrainTicket;
import com.example.domain.ticket.repository.TrainTicketRepository;
import com.example.domain.ticket.service.RevenueOptimizationService;
import com.example.infrastructure.config.StationQuotaProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 收益优化服务实现类
 * <p>通过动态调整座位配额、处理后补订单和执行超售策略，实现收益最大化</p>
 *
 * @author lifei
 * @date 2026/3/17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RevenueOptimizationServiceImpl implements RevenueOptimizationService {

    private final TrainTicketRepository ticketRepository;
    private final StationQuotaProperties quotaProperties;
    private final OrderRepository orderRepository;

    /** 后补订单状态：待处理 */
    private static final int WAITING_ORDER_STATUS = 0;

    /** 后补订单状态：配票成功 */
    private static final int ALLOCATED_SUCCESS_STATUS = 1;

    /** 后补订单状态：配票失败 */
    private static final int ALLOCATED_FAILED_STATUS = 2;

    /** 订单状态：已完成（用于计算收入） */
    private static final int ORDER_COMPLETED_STATUS = 3;

    /** 滞销区间售出率阈值（低于此值视为滞销） */
    private static final double SLOW_SELL_THRESHOLD = 0.3;

    /** 热销区间售出率阈值（高于此值视为热销） */
    private static final double HOT_SELL_THRESHOLD = 0.8;

    /** 安全库存保留比例 */
    private static final int LOW_STOCK_KEEP_RATIO = 5;
    private static final int NORMAL_STOCK_KEEP_RATIO = 10;

    /** 超售比例（5%） */
    private static final double OVERDRAFT_RATIO = 0.05;

    /** 热销区间固定增加配额数 */
    private static final int HOT_SELL_INCREASE_COUNT = 10;

    /**
     * 每 6 小时执行一次收益优化任务
     * <p>处理未来 3 天内的车次，进行座位重新分配和超售处理</p>
     */
    @Scheduled(cron = "0 0 */6 * * ?")
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeOptimizationTask() {
        log.info("开始执行收益优化任务...");

        LocalDate today = LocalDate.now();

        // 处理未来 3 天内的车次（收益最大化调整期）
        for (int i = 0; i <= quotaProperties.getRevenueOptimizeDays(); i++) {
            LocalDate targetDate = today.plusDays(i);

            // 获取该车次的所有车票
            List<TrainTicket> tickets = ticketRepository.findByDepartDate(targetDate);

            // 按车次分组处理
            tickets.stream()
                    .map(TrainTicket::getTrainNumber)
                    .distinct()
                    .forEach(trainNumber -> optimizeTrainRevenue(trainNumber, targetDate));
        }

        log.info("收益优化任务执行完成");
    }

    /**
     * 为指定车次执行完整的收益优化流程
     * <p>包括：重新分配未卖出车票、处理后补订单、执行超售策略</p>
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void optimizeTrainRevenue(String trainNumber, LocalDate departDate) {
        log.info("为车次 {} 执行收益优化，日期：{}", trainNumber, departDate);

        long daysUntilDeparture = java.time.temporal.ChronoUnit.DAYS.between(
                LocalDate.now(), departDate);

        // 只在发车前指定天数内执行
        if (daysUntilDeparture > quotaProperties.getRevenueOptimizeDays()) {
            log.debug("车次 {} 距离发车还有 {} 天，暂不执行收益优化", trainNumber, daysUntilDeparture);
            return;
        }

        // 1. 重新分配未卖出车票
        int redistributed = redistributeUnsoldTickets(trainNumber, departDate);

        // 2. 处理后补订单
        int successfulAllocations = processWaitingOrders(trainNumber, departDate);

        // 3. 执行超售策略
        int overdraftSeats = executeOverdraftStrategy(trainNumber, departDate, "二等座");

        log.info("收益优化完成：重新分配{}座，成功配票{}单，超售{}座",
                redistributed, successfulAllocations, overdraftSeats);
    }

    /**
     * 重新分配未卖出车票的配额
     * <p>将滞销区间的座位调配到热销区间，提高整体上座率和收益</p>
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 调整的座位数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int redistributeUnsoldTickets(String trainNumber, LocalDate departDate) {
        log.info("重新分配车次 {} 的未卖出车票", trainNumber);

        int totalRedistributed = 0;

        // 获取该车次的所有车票
        List<TrainTicket> tickets = ticketRepository.findByRouteAndDate(
                trainNumber, trainNumber, departDate);

        // 分析销售情况并调整配额
        for (TrainTicket ticket : tickets) {
            double sellThroughRate = calculateSellThroughRate(ticket);

            // 如果售罄率低于阈值，认为是滞销区间
            if (sellThroughRate < SLOW_SELL_THRESHOLD) {
                // 减少该区间的配额
                int reduction = calculateReduction(ticket, sellThroughRate);
                if (reduction > 0) {
                    adjustTicketQuota(ticket, -reduction);
                    totalRedistributed += reduction;

                    log.debug("滞销区间：{} -> {}, 售出率：{:.2f}%, 减少配额：{}",
                            ticket.getFromStation(), ticket.getToStation(),
                            sellThroughRate * 100, reduction);
                }
            }
            // 如果售罄率高于阈值，认为是热销区间
            else if (sellThroughRate > HOT_SELL_THRESHOLD) {
                // 增加该区间的配额（从滞销区间调配）
                int increase = calculateIncrease(ticket);
                if (increase > 0) {
                    adjustTicketQuota(ticket, increase);

                    log.debug("热销区间：{} -> {}, 售出率：{:.2f}%, 增加配额：{}",
                            ticket.getFromStation(), ticket.getToStation(),
                            sellThroughRate * 100, increase);
                }
            }
        }

        return totalRedistributed;
    }

    /**
     * 处理后补订单配票
     * <p>为所有后补订单尝试分配座位</p>
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 成功配票的订单数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int processWaitingOrders(String trainNumber, LocalDate departDate) {
        log.info("处理后补订单，车次：{}, 日期：{}", trainNumber, departDate);

        int successfulCount = 0;

        // 获取后补订单列表（按创建时间排序）
        List<WaitingOrder> waitingOrders = getWaitingOrders(trainNumber, departDate);

        for (WaitingOrder order : waitingOrders) {
            boolean allocated = allocateSeatForOrder(order, trainNumber, departDate);
            if (allocated) {
                successfulCount++;
                order.setStatus(1); // 配票成功
                log.info("后补订单 {} 配票成功：{} -> {}, 席别：{}",
                        order.getOrderNo(), order.getFromStation(),
                        order.getToStation(), order.getSeatType());
            } else {
                order.setStatus(2); // 配票失败
                log.warn("后补订单 {} 配票失败：{} -> {}, 席别：{}",
                        order.getOrderNo(), order.getFromStation(),
                        order.getToStation(), order.getSeatType());
            }
        }

        log.info("成功配票 {} 单", successfulCount);
        return successfulCount;
    }

    /**
     * 执行超售策略
     * <p>根据历史数据和当前销售情况，适当超售以提高上座率</p>
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @param seatType 席别类型
     * @return 超售的座位数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int executeOverdraftStrategy(String trainNumber, LocalDate departDate,
                                        String seatType) {
        log.info("执行超售策略，车次：{}, 席别：{}", trainNumber, seatType);

        // 检查该席别是否允许超售
        StationQuotaProperties.SeatTypeConfig seatTypeConfig = quotaProperties.getSeatTypes().get(seatType);
        if (seatTypeConfig == null || !Boolean.TRUE.equals(seatTypeConfig.getAllowOverdraft())) {
            log.debug("席别 {} 不允许超售，跳过", seatType);
            return 0;
        }

        // 获取该席别的所有车票
        List<TrainTicket> tickets = ticketRepository.findByRouteAndDate(
                trainNumber, trainNumber, departDate);

        int totalOverdraft = 0;

        for (TrainTicket ticket : tickets) {
            if (!seatType.equals(ticket.getSeatType())) {
                continue;
            }

            // 计算超售数量
            int overdraftSeats = calculateOverdraftSeats(ticket);

            if (overdraftSeats > 0) {
                // 检查是否超过最大超售比例
                int maxOverdraft = (int) (ticket.getTotalSeats() *
                        seatTypeConfig.getOverdraftRatio());
                int actualOverdraft = Math.min(overdraftSeats, maxOverdraft);

                if (actualOverdraft > 0) {
                    // 增加可用座位数（超售）
                    int newAvailable = ticket.getAvailableSeats() + actualOverdraft;
                    ticket.setAvailableSeats(newAvailable);
                    ticketRepository.save(ticket);

                    totalOverdraft += actualOverdraft;

                    log.debug("超售：{} -> {}, 原座位：{}, 超售：{}, 新座位：{}",
                            ticket.getFromStation(), ticket.getToStation(),
                            ticket.getTotalSeats(), actualOverdraft, newAvailable);
                }
            }
        }

        log.info("超售策略执行完成，共超售 {} 个座位", totalOverdraft);
        return totalOverdraft;
    }

    /**
     * 查询收益优化报告
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 优化报告信息
     */
    @Override
    public OptimizationReport getOptimizationReport(String trainNumber, LocalDate departDate) {
        OptimizationReport report = new OptimizationReport();
        report.setTrainNumber(trainNumber);
        report.setDepartDate(departDate);

        // 获取该车次的所有车票
        List<TrainTicket> tickets = ticketRepository.findByRouteAndDate(
                trainNumber, trainNumber, departDate);

        if (tickets.isEmpty()) {
            log.info("车次 {} 在 {} 没有车票信息", trainNumber, departDate);
            return report;
        }

        // 统计数据
        int totalSeats = 0;
        int soldSeats = 0;
        int availableSeats = 0;

        for (TrainTicket ticket : tickets) {
            totalSeats += ticket.getTotalSeats();
            availableSeats += ticket.getAvailableSeats();
            soldSeats += ticket.getTotalSeats() - ticket.getAvailableSeats();
        }

        report.setTotalSeats(totalSeats);
        report.setSoldSeats(soldSeats);
        report.setAvailableSeats(availableSeats);

        // 计算售出率
        if (totalSeats > 0) {
            report.setSellThroughRate((double) soldSeats / totalSeats);
        }

        // 获取后补订单数量
        List<WaitingOrder> waitingOrders = getWaitingOrders(trainNumber, departDate);
        report.setWaitingOrders(waitingOrders.size());

        // 统计成功配票数量
        int successfulAllocations = countSuccessfulAllocations(trainNumber, departDate);
        report.setSuccessfulAllocations(successfulAllocations);

        // 统计重新分配的座位数
        int redistributedSeats = countRedistributedSeats(tickets);
        report.setRedistributedSeats(redistributedSeats);

        // 统计超售座位数
        int overdraftSeats = countOverdraftSeats(tickets);
        report.setOverdraftSeats(overdraftSeats);

        // 计算预估收益
        BigDecimal estimatedRevenue = calculateEstimatedRevenue(tickets, overdraftSeats);
        report.setEstimatedRevenue(estimatedRevenue);

        report.setLastOptimizeTime(LocalDateTime.now());

        log.info("生成收益优化报告 - 车次：{}, 日期：{}, 总座位：{}, 已售：{}, 售出率：{:.2f}%, 预估收益：{}",
                trainNumber, departDate, totalSeats, soldSeats,
                report.getSellThroughRate() * 100, report.getEstimatedRevenue());

        return report;
    }

    /**
     * 获取后补订单列表
     * <p>按创建时间升序排列，优先处理早期订单</p>
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 后补订单列表
     */
    /**
     * 获取后补订单列表
     * <p>按创建时间升序排列，优先处理早期订单</p>
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 后补订单列表
     */
    private List<WaitingOrder> getWaitingOrders(String trainNumber, LocalDate departDate) {
        try {
            // 从订单 Repository 查询该车次的所有订单
            List<Order> orders = orderRepository.findByTrainNumberAndDate(trainNumber, departDate);

            // 筛选状态为后补的订单（status = 0）并按创建时间排序
            return orders.stream()
                    .filter(order -> order.getStatus() == WAITING_ORDER_STATUS)
                    .sorted(Comparator.comparing(Order::getCreateTime))
                    .map(this::convertToWaitingOrder)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("获取后补订单失败 - 车次：{}, 日期：{}", trainNumber, departDate, e);
            return List.of();
        }
    }

    /**
     * 将订单实体转换为后补订单对象
     *
     * @param order 订单实体
     * @return 后补订单对象
     */
    private WaitingOrder convertToWaitingOrder(Order order) {
        WaitingOrder waitingOrder = new WaitingOrder();
        waitingOrder.setOrderId(order.getId());
        waitingOrder.setOrderNo(order.getOrderNo());
        waitingOrder.setUserId(order.getUserId());
        waitingOrder.setFromStation(order.getFromStation());
        waitingOrder.setToStation(order.getToStation());
        waitingOrder.setSeatType(order.getSeatType());

        // 从乘客信息中获取人数
        if (order.getPassengers() != null && !order.getPassengers().isEmpty()) {
            waitingOrder.setPassengerCount(order.getPassengers().size());
        } else {
            waitingOrder.setPassengerCount(1);
        }

        waitingOrder.setCreateTime(order.getCreateTime());
        waitingOrder.setStatus(order.getStatus());

        return waitingOrder;
    }

    /**
     * 统计成功的配票数量
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 成功配票的数量
     */
    private int countSuccessfulAllocations(String trainNumber, LocalDate departDate) {
        try {
            List<Order> orders = orderRepository.findByTrainNumberAndDate(trainNumber, departDate);

            return (int) orders.stream()
                    .filter(order -> order.getStatus() == ALLOCATED_SUCCESS_STATUS)
                    .count();
        } catch (Exception e) {
            log.warn("统计成功配票数量失败 - 车次：{}, 日期：{}", trainNumber, departDate, e);
            return 0;
        }
    }

    /**
     * 统计重新分配的座位数
     *
     * @param tickets 车票列表
     * @return 重新分配的座位数
     */
    private int countRedistributedSeats(List<TrainTicket> tickets) {
        int redistributedSeats = 0;

        for (TrainTicket ticket : tickets) {
            double sellThroughRate = calculateSellThroughRate(ticket);

            // 热销区间增加的座位视为重新分配的结果
            if (sellThroughRate > HOT_SELL_THRESHOLD) {
                // 假设原始容量是当前容量减去增加的量
                int originalCapacity = ticket.getTotalSeats() - HOT_SELL_INCREASE_COUNT;
                if (originalCapacity >= 0 && ticket.getTotalSeats() > 0) {
                    redistributedSeats += HOT_SELL_INCREASE_COUNT;
                }
            }
        }

        return redistributedSeats;
    }

    /**
     * 统计超售座位数
     *
     * @param tickets 车票列表
     * @return 超售的座位数
     */
    private int countOverdraftSeats(List<TrainTicket> tickets) {
        int overdraftSeats = 0;

        for (TrainTicket ticket : tickets) {
            // 如果可用座位数大于总座位数，说明有超售
            if (ticket.getAvailableSeats() > ticket.getTotalSeats()) {
                overdraftSeats += ticket.getAvailableSeats() - ticket.getTotalSeats();
            }
        }

        return overdraftSeats;
    }

    /**
     * 计算预估收益
     *
     * @param tickets 车票列表
     * @param overdraftSeats 超售座位数
     * @return 预估收益
     */
    private BigDecimal calculateEstimatedRevenue(List<TrainTicket> tickets,
                                                 int overdraftSeats) {
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalSoldSeats = 0;

        // 计算实际销售收入
        for (TrainTicket ticket : tickets) {
            int soldSeats = ticket.getTotalSeats() - ticket.getAvailableSeats();
            totalSoldSeats += soldSeats;

            if (ticket.getPrice() != null && soldSeats > 0) {
                BigDecimal ticketRevenue = ticket.getPrice()
                        .multiply(BigDecimal.valueOf(soldSeats));
                totalRevenue = totalRevenue.add(ticketRevenue);
            }
        }

        // 计算超售座位的潜在收入
        if (overdraftSeats > 0) {
            BigDecimal avgPrice;

            if (totalSoldSeats > 0) {
                // 使用平均票价
                avgPrice = totalRevenue.divide(
                        BigDecimal.valueOf(totalSoldSeats),
                        2,
                        java.math.RoundingMode.HALF_UP
                );
            } else if (!tickets.isEmpty() && tickets.get(0).getPrice() != null) {
                // 如果没有已售座位，使用第一张车票的价格
                avgPrice = tickets.get(0).getPrice();
            } else {
                avgPrice = BigDecimal.ZERO;
            }

            BigDecimal overdraftRevenue = avgPrice.multiply(
                    BigDecimal.valueOf(overdraftSeats));
            totalRevenue = totalRevenue.add(overdraftRevenue);
        }

        return totalRevenue;
    }

    /**
     * 计算车票售出率
     *
     * @param ticket 车票实体
     * @return 售出率（0.0-1.0）
     */
    private double calculateSellThroughRate(TrainTicket ticket) {
        if (ticket.getTotalSeats() == 0) {
            return 0.0;
        }
        int soldSeats = ticket.getTotalSeats() - ticket.getAvailableSeats();
        return (double) soldSeats / ticket.getTotalSeats();
    }

    /**
     * 计算需要减少的配额数量
     * <p>针对滞销区间，保留一定比例的安全库存</p>
     *
     * @param ticket 车票实体
     * @param sellThroughRate 售出率
     * @return 减少的配额数量
     */
    private int calculateReduction(TrainTicket ticket, double sellThroughRate) {
        int available = ticket.getAvailableSeats();
        // 保留一定比例的安全库存
        int keepRatio = sellThroughRate < 0.1 ? LOW_STOCK_KEEP_RATIO : NORMAL_STOCK_KEEP_RATIO;
        int toReduce = Math.max(0, available - keepRatio);
        return Math.min(toReduce, available / 2); // 最多减少 50%
    }

    /**
     * 计算需要增加的配额数量
     * <p>针对热销区间，根据需求程度增加配额</p>
     *
     * @param ticket 车票实体
     * @return 增加的配额数量
     */
    private int calculateIncrease(TrainTicket ticket) {
        // 根据需求程度增加
        return HOT_SELL_INCREASE_COUNT; // 简化处理，固定增加 10 个
    }

    /**
     * 调整车票配额
     * <p>同时更新总座位数和可用座位数</p>
     *
     * @param ticket 车票实体
     * @param adjustment 调整数量（正数增加，负数减少）
     */
    private void adjustTicketQuota(TrainTicket ticket, int adjustment) {
        int newTotal = ticket.getTotalSeats() + adjustment;
        int newAvailable = Math.max(0, ticket.getAvailableSeats() + adjustment);

        ticket.setTotalSeats(newTotal);
        ticket.setAvailableSeats(newAvailable);
        ticketRepository.save(ticket);
    }

    /**
     * 计算超售座位数
     * <p>按基础容量的固定比例计算超售数量</p>
     *
     * @param ticket 车票实体
     * @return 超售的座位数
     */
    private int calculateOverdraftSeats(TrainTicket ticket) {
        // 根据历史数据和当前销售情况计算
        // 这里简化处理，按固定比例超售
        int baseCapacity = ticket.getTotalSeats();
        return (int) (baseCapacity * OVERDRAFT_RATIO);
    }

    /**
     * 为后补订单分配座位
     * <p>根据订单需求和当前余票情况进行配票</p>
     *
     * @param order 后补订单信息
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 是否分配成功
     */
    private boolean allocateSeatForOrder(WaitingOrder order, String trainNumber,
                                         LocalDate departDate) {
        // 获取符合订单区间的车票
        List<TrainTicket> tickets = ticketRepository.findByRouteAndDate(
                order.getFromStation(), order.getToStation(), departDate);

        for (TrainTicket ticket : tickets) {
            if (!order.getSeatType().equals(ticket.getSeatType())) {
                continue;
            }

            // 检查余票是否充足
            if (ticket.getAvailableSeats() >= order.getPassengerCount()) {
                // 扣减座位
                boolean success = ticketRepository.decreaseSeat(
                        ticket.getId(),
                        ticket.getSeatType(),
                        order.getPassengerCount());

                if (success) {
                    log.info("为后补订单 {} 成功分配座位：{} -> {}, 席别：{}, 人数：{}",
                            order.getOrderNo(), order.getFromStation(),
                            order.getToStation(), order.getSeatType(),
                            order.getPassengerCount());
                    return true;
                }
            }
        }

        log.warn("后补订单 {} 无法分配座位，余票不足", order.getOrderNo());
        return false;
    }
}
