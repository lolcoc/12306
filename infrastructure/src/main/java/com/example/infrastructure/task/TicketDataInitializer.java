package com.example.infrastructure.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.infrastructure.config.DataInitProperties;
import com.example.infrastructure.ticket.mapper.TrainTicketMapper;
import com.example.infrastructure.ticket.po.TrainTicketPO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

/**
 * 车票数据初始化器
 * 应用启动时自动初始化基础车票数据
 *
 * @author lifei
 * @date 2026/3/17
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TicketDataInitializer implements CommandLineRunner {

    private final TrainTicketMapper trainTicketMapper;
    private final DataInitProperties dataInitProperties;

    private static final Integer STATUS_SELLING = 1;
    private static final String SEAT_BUSINESS = "商务座";
    private static final String SEAT_FIRST_CLASS = "一等座";
    private static final String SEAT_SECOND_CLASS = "二等座";
    private static final String SEAT_SOFT_SLEEPER = "软卧";
    private static final String SEAT_HARD_SLEEPER = "硬卧";
    private static final String SEAT_HARD_SEAT = "硬座";

    @Override
    public void run(String... args) {
        // 检查是否启用数据初始化
        if (!dataInitProperties.isEnabled()) {
            log.info("数据初始化功能已禁用，跳过初始化");
            return;
        }

        log.info("开始检查并初始化车票数据...");

        try {
            // 检查是否已有数据
            Long count = trainTicketMapper.selectCount(null);
            if (count > 0) {
                if (dataInitProperties.isSkipIfDataExists()) {
                    log.info("数据库中已有 {} 条车票数据，跳过初始化", count);
                    return;
                } else {
                    log.info("数据库中有 {} 条车票数据，继续初始化", count);
                }
            }

            log.info("开始初始化基础车票数据...");
            initializeTickets();
            log.info("车票数据初始化完成！");

        } catch (Exception e) {
            log.error("车票数据初始化失败", e);
        }
    }

    /**
     * 初始化车票数据
     */
    private void initializeTickets() {
        List<TrainTicketPO> tickets = generateSampleTickets();

        int successCount = 0;
        for (TrainTicketPO ticket : tickets) {
            try {
                // 检查是否已存在
                LambdaQueryWrapper<TrainTicketPO> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(TrainTicketPO::getTrainNumber, ticket.getTrainNumber())
                        .eq(TrainTicketPO::getFromStation, ticket.getFromStation())
                        .eq(TrainTicketPO::getToStation, ticket.getToStation())
                        .eq(TrainTicketPO::getDepartDate, ticket.getDepartDate())
                        .eq(TrainTicketPO::getSeatType, ticket.getSeatType());

                Long existsCount = trainTicketMapper.selectCount(wrapper);
                if (existsCount == 0) {
                    trainTicketMapper.insert(ticket);
                    successCount++;
                }
            } catch (Exception e) {
                log.warn("插入车票数据失败：trainNumber={}, from={}, to={}",
                        ticket.getTrainNumber(), ticket.getFromStation(), ticket.getToStation(), e);
            }
        }

        log.info("成功初始化 {} 条车票数据", successCount);
    }

    /**
     * 生成示例车票数据
     */
    private List<TrainTicketPO> generateSampleTickets() {
        LocalDate today = LocalDate.now();
        LocalTime midnight = LocalTime.of(0, 0);
        LocalDateTime baseTime = LocalDateTime.of(today, midnight);

        return Arrays.asList(
                // G1 次列车 - 北京南 -> 上海虹桥 (08:00-12:30)
                createTicket("G1", "北京南", "上海虹桥", today.plusDays(1),
                        baseTime.plusHours(8), baseTime.plusHours(12).plusMinutes(30),
                        SEAT_BUSINESS, new BigDecimal("1748.00"), 10, 10),
                createTicket("G1", "北京南", "上海虹桥", today.plusDays(1),
                        baseTime.plusHours(8), baseTime.plusHours(12).plusMinutes(30),
                        SEAT_FIRST_CLASS, new BigDecimal("933.00"), 50, 50),
                createTicket("G1", "北京南", "上海虹桥", today.plusDays(1),
                        baseTime.plusHours(8), baseTime.plusHours(12).plusMinutes(30),
                        SEAT_SECOND_CLASS, new BigDecimal("553.00"), 200, 200),

                // G2 次列车 - 上海虹桥 -> 北京南 (09:00-13:30)
                createTicket("G2", "上海虹桥", "北京南", today.plusDays(1),
                        baseTime.plusHours(9), baseTime.plusHours(13).plusMinutes(30),
                        SEAT_BUSINESS, new BigDecimal("1748.00"), 10, 10),
                createTicket("G2", "上海虹桥", "北京南", today.plusDays(1),
                        baseTime.plusHours(9), baseTime.plusHours(13).plusMinutes(30),
                        SEAT_FIRST_CLASS, new BigDecimal("933.00"), 50, 50),
                createTicket("G2", "上海虹桥", "北京南", today.plusDays(1),
                        baseTime.plusHours(9), baseTime.plusHours(13).plusMinutes(30),
                        SEAT_SECOND_CLASS, new BigDecimal("553.00"), 200, 200),

                // G3 次列车 - 北京南 -> 广州南 (08:00-16:30)
                createTicket("G3", "北京南", "广州南", today.plusDays(1),
                        baseTime.plusHours(8), baseTime.plusHours(16).plusMinutes(30),
                        SEAT_BUSINESS, new BigDecimal("2735.00"), 10, 10),
                createTicket("G3", "北京南", "广州南", today.plusDays(1),
                        baseTime.plusHours(8), baseTime.plusHours(16).plusMinutes(30),
                        SEAT_FIRST_CLASS, new BigDecimal("1380.00"), 50, 50),
                createTicket("G3", "北京南", "广州南", today.plusDays(1),
                        baseTime.plusHours(8), baseTime.plusHours(16).plusMinutes(30),
                        SEAT_SECOND_CLASS, new BigDecimal("862.00"), 200, 200),

                // G4 次列车 - 广州南 -> 北京西 (09:00-17:30)
                createTicket("G4", "广州南", "北京西", today.plusDays(1),
                        baseTime.plusHours(9), baseTime.plusHours(17).plusMinutes(30),
                        SEAT_BUSINESS, new BigDecimal("2735.00"), 10, 10),
                createTicket("G4", "广州南", "北京西", today.plusDays(1),
                        baseTime.plusHours(9), baseTime.plusHours(17).plusMinutes(30),
                        SEAT_FIRST_CLASS, new BigDecimal("1380.00"), 50, 50),
                createTicket("G4", "广州南", "北京西", today.plusDays(1),
                        baseTime.plusHours(9), baseTime.plusHours(17).plusMinutes(30),
                        SEAT_SECOND_CLASS, new BigDecimal("862.00"), 200, 200),

                // G5 次列车 - 上海虹桥 -> 广州南 (10:00-17:00)
                createTicket("G5", "上海虹桥", "广州南", today.plusDays(1),
                        baseTime.plusHours(10), baseTime.plusHours(17),
                        SEAT_BUSINESS, new BigDecimal("2171.00"), 10, 10),
                createTicket("G5", "上海虹桥", "广州南", today.plusDays(1),
                        baseTime.plusHours(10), baseTime.plusHours(17),
                        SEAT_FIRST_CLASS, new BigDecimal("1095.00"), 50, 50),
                createTicket("G5", "上海虹桥", "广州南", today.plusDays(1),
                        baseTime.plusHours(10), baseTime.plusHours(17),
                        SEAT_SECOND_CLASS, new BigDecimal("685.00"), 200, 200),

                // D1 次列车 - 北京 -> 天津 (07:00-07:35)
                createTicket("D1", "北京", "天津", today.plusDays(1),
                        baseTime.plusHours(7), baseTime.plusHours(7).plusMinutes(35),
                        SEAT_FIRST_CLASS, new BigDecimal("65.00"), 100, 100),
                createTicket("D1", "北京", "天津", today.plusDays(1),
                        baseTime.plusHours(7), baseTime.plusHours(7).plusMinutes(35),
                        SEAT_SECOND_CLASS, new BigDecimal("54.50"), 300, 300),

                // D2 次列车 - 天津 -> 北京 (08:00-08:35)
                createTicket("D2", "天津", "北京", today.plusDays(1),
                        baseTime.plusHours(8), baseTime.plusHours(8).plusMinutes(35),
                        SEAT_FIRST_CLASS, new BigDecimal("65.00"), 100, 100),
                createTicket("D2", "天津", "北京", today.plusDays(1),
                        baseTime.plusHours(8), baseTime.plusHours(8).plusMinutes(35),
                        SEAT_SECOND_CLASS, new BigDecimal("54.50"), 300, 300),

                // Z1 次列车 - 北京西 -> 西安 (21:00-次日 09:30)
                createTicket("Z1", "北京西", "西安", today.plusDays(1),
                        baseTime.plusHours(21), baseTime.plusDays(1).plusHours(9).plusMinutes(30),
                        SEAT_SOFT_SLEEPER, new BigDecimal("525.00"), 50, 50),
                createTicket("Z1", "北京西", "西安", today.plusDays(1),
                        baseTime.plusHours(21), baseTime.plusDays(1).plusHours(9).plusMinutes(30),
                        SEAT_HARD_SLEEPER, new BigDecimal("328.00"), 150, 150),
                createTicket("Z1", "北京西", "西安", today.plusDays(1),
                        baseTime.plusHours(21), baseTime.plusDays(1).plusHours(9).plusMinutes(30),
                        SEAT_HARD_SEAT, new BigDecimal("189.00"), 200, 200),

                // T1 次列车 - 上海南 -> 昆明 (18:00-第三日 10:00)
                createTicket("T1", "上海南", "昆明", today.plusDays(1),
                        baseTime.plusHours(18), baseTime.plusDays(2).plusHours(10),
                        SEAT_SOFT_SLEEPER, new BigDecimal("680.00"), 40, 40),
                createTicket("T1", "上海南", "昆明", today.plusDays(1),
                        baseTime.plusHours(18), baseTime.plusDays(2).plusHours(10),
                        SEAT_HARD_SLEEPER, new BigDecimal("426.00"), 120, 120),
                createTicket("T1", "上海南", "昆明", today.plusDays(1),
                        baseTime.plusHours(18), baseTime.plusDays(2).plusHours(10),
                        SEAT_HARD_SEAT, new BigDecimal("251.00"), 180, 180)
        );
    }

    /**
     * 创建单张车票
     */
    private TrainTicketPO createTicket(String trainNumber, String fromStation, String toStation,
                                       LocalDate departDate, LocalDateTime departTime,
                                       LocalDateTime arriveTime, String seatType,
                                       BigDecimal price, Integer totalSeats, Integer availableSeats) {
        TrainTicketPO ticket = new TrainTicketPO();
        ticket.setTrainNumber(trainNumber);
        ticket.setFromStation(fromStation);
        ticket.setToStation(toStation);
        ticket.setDepartDate(departDate);
        ticket.setDepartTime(departTime);
        ticket.setArriveTime(arriveTime);
        ticket.setSeatType(seatType);
        ticket.setPrice(price);
        ticket.setTotalSeats(totalSeats);
        ticket.setAvailableSeats(availableSeats);
        ticket.setStatus(STATUS_SELLING);
        ticket.setCreateTime(LocalDateTime.now());
        ticket.setUpdateTime(LocalDateTime.now());
        return ticket;
    }
}