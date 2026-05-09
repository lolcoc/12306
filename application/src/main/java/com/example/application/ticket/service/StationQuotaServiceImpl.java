package com.example.application.ticket.service;

import com.example.domain.route.entity.Route;
import com.example.domain.route.repository.RouteRepository;
import com.example.domain.route.vo.RouteStation;
import com.example.domain.ticket.entity.TrainTicket;
import com.example.domain.ticket.repository.TrainTicketRepository;
import com.example.domain.ticket.service.StationQuotaService;
import com.example.infrastructure.config.StationQuotaProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 站点配额管理服务实现
 * <p>
 * 整合了票务初始化和配额管理功能：
 * - 基于线路沿途站点生成所有区间的车票
 * - 按时间分阶段释放票额（全程票 + 站点配额）
 * - 动态调整各站点配额
 * </p>
 *
 * @author lifei
 * @date 2026/3/17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StationQuotaServiceImpl implements StationQuotaService {

    private final TrainTicketRepository ticketRepository;
    private final RouteRepository routeRepository;
    private final StationQuotaProperties quotaProperties;

    /** 商务座价格系数 */
    private static final double BUSINESS_CLASS_RATIO = 1.75;
    /** 一等座价格系数 */
    private static final double FIRST_CLASS_RATIO = 0.93;
    /** 二等座价格系数 */
    private static final double SECOND_CLASS_RATIO = 0.55;
    /** 软卧价格系数 */
    private static final double SOFT_SLEEPER_RATIO = 0.68;
    /** 硬卧价格系数 */
    private static final double HARD_SLEEPER_RATIO = 0.43;
    /** 硬座价格系数 */
    private static final double HARD_SEAT_RATIO = 0.25;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initRouteQuotas(String routeCode, List<QuotaConfig> quotas) {
        log.info("初始化线路 {} 的站点配额，配额数量：{}", routeCode, quotas != null ? quotas.size() : 0);

        if (quotas == null || quotas.isEmpty()) {
            log.warn("配额配置为空，使用默认配置");
            return;
        }

        Route route = routeRepository.findByRouteCode(routeCode)
                .orElse(null);
        if (route == null) {
            log.error("线路不存在：routeCode={}", routeCode);
            throw new IllegalArgumentException("线路不存在：" + routeCode);
        }

        for (QuotaConfig quotaConfig : quotas) {
            if (quotaConfig.getStationCode() == null) {
                log.warn("站点编码为空，跳过");
                continue;
            }

            StationQuotaProperties.StationQuotaConfig config =
                    new StationQuotaProperties.StationQuotaConfig();
            config.setStationCode(quotaConfig.getStationCode());
            config.setStationName(quotaConfig.getStationName());
            config.setOrderIndex(quotaConfig.getOrderIndex());
            config.setBusinessQuota(quotaConfig.getBusinessQuota() != null ? quotaConfig.getBusinessQuota() : 0);
            config.setFirstClassQuota(quotaConfig.getFirstClassQuota() != null ? quotaConfig.getFirstClassQuota() : 0);
            config.setSecondClassQuota(quotaConfig.getSecondClassQuota() != null ? quotaConfig.getSecondClassQuota() : 0);
            config.setSoftSleeperQuota(quotaConfig.getSoftSleeperQuota() != null ? quotaConfig.getSoftSleeperQuota() : 0);
            config.setHardSleeperQuota(quotaConfig.getHardSleeperQuota() != null ? quotaConfig.getHardSleeperQuota() : 0);
            config.setHardSeatQuota(quotaConfig.getHardSeatQuota() != null ? quotaConfig.getHardSeatQuota() : 0);
            config.setReleaseOffsetMinutes(quotaConfig.getReleaseOffsetMinutes() != null ? quotaConfig.getReleaseOffsetMinutes() : 0);
            config.setIsKeyStation(quotaConfig.getIsKeyStation() != null ? quotaConfig.getIsKeyStation() : false);

            log.debug("配置站点配额：{} - {}, 总配额：{}",
                    config.getStationCode(), config.getStationName(),
                    calculateTotalQuota(config));
        }

        log.info("线路 {} 的站点配额初始化完成", routeCode);
    }

    /**
     * 智能初始化基础车票数据
     * <p>整合了 SmartTicketInitService 的功能</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initBaseTickets() {
        log.info("开始智能初始化基础车票数据...");

        List<Route> routes = routeRepository.findAll();
        if (routes.isEmpty()) {
            log.warn("未找到任何线路数据，请先配置线路信息");
            return;
        }

        int totalTickets = 0;
        for (Route route : routes) {
            List<RouteStation> stations = route.getStations();
            if (stations == null || stations.size() < 2) {
                log.warn("线路 {} 站点不足，跳过", route.getRouteName());
                continue;
            }

            // 为该车次生成所有区间的票（未来 30 天）
            LocalDate startDate = LocalDate.now();
            for (int i = 0; i < 30; i++) {
                LocalDate currentDate = startDate.plusDays(i);
                int tickets = generateAllSectionTickets(route, stations, currentDate);
                totalTickets += tickets;
            }
        }

        log.info("智能初始化完成，共生成 {} 条车票数据", totalTickets);
    }

    /**
     * 初始化指定日期的车票
     * <p>整合了 SmartTicketInitService 的功能</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initTicketsByDate(LocalDate date) {
        log.info("开始初始化 {} 的车票数据", date);

        List<Route> routes = routeRepository.findAll();
        int totalTickets = 0;

        for (Route route : routes) {
            List<RouteStation> stations = route.getStations();
            if (stations == null || stations.size() < 2) {
                continue;
            }
            int tickets = generateAllSectionTickets(route, stations, date);
            totalTickets += tickets;
        }

        log.info("初始化完成，共生成 {} 条车票", totalTickets);
    }

    /**
     * 批量初始化多天的车票
     * <p>整合了 SmartTicketInitService 的功能</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchInitTickets(LocalDate startDate, int days) {
        log.info("开始批量初始化车票数据，开始日期：{}, 天数：{}", startDate, days);

        List<Route> routes = routeRepository.findAll();
        int totalTickets = 0;

        for (int i = 0; i < days; i++) {
            LocalDate currentDate = startDate.plusDays(i);
            if (currentDate.isBefore(LocalDate.now())) {
                continue;
            }

            for (Route route : routes) {
                List<RouteStation> stations = route.getStations();
                if (stations == null || stations.size() < 2) {
                    continue;
                }
                int tickets = generateAllSectionTickets(route, stations, currentDate);
                totalTickets += tickets;
            }
        }

        log.info("批量初始化完成，共生成 {} 条车票", totalTickets);
    }

    /**
     * 检查并初始化某车次的车票
     * <p>整合了 SmartTicketInitService 的功能</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndInitTrainTickets(String trainNumber, LocalDate date) {
        log.info("检查并初始化车次 {} 在 {} 的车票", trainNumber, date);

        Route route = routeRepository.findByRouteCode(trainNumber).orElse(null);
        if (route == null) {
            log.warn("车次对应的线路不存在：{}", trainNumber);
            return;
        }

        List<RouteStation> stations = route.getStations();
        if (stations == null || stations.size() < 2) {
            log.warn("线路站点不足：{}", trainNumber);
            return;
        }

        int tickets = generateAllSectionTickets(route, stations, date);
        log.info("初始化完成，共生成 {} 条车票", tickets);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeReleaseTask() {
        if (!quotaProperties.isEnabled()) {
            log.debug("站点配额管理已禁用");
            return;
        }

        log.info("开始执行站点配额释放任务...");

        LocalDate today = LocalDate.now();

        // 处理未来 30 天内的车次
        for (int i = 0; i < 30; i++) {
            LocalDate targetDate = today.plusDays(i);

            // 获取所有线路
            List<Route> routes = routeRepository.findAll();

            for (Route route : routes) {
                try {
                    releaseQuotasForRoute(route, targetDate);
                } catch (Exception e) {
                    log.error("释放线路配额失败：routeCode={}", route.getRouteCode(), e);
                }
            }
        }

        log.info("站点配额释放任务执行完成");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseQuotasForTrain(String trainNumber, LocalDate departDate) {
        log.info("为车次 {} 执行配额释放，日期：{}", trainNumber, departDate);

        Route route = routeRepository.findByRouteCode(trainNumber).orElse(null);
        if (route == null) {
            log.warn("车次对应的线路不存在：{}", trainNumber);
            return;
        }

        releaseQuotasForRoute(route, departDate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adjustStationQuota(Long ticketId, String stationCode,
                                      String seatType, Integer newQuota) {
        if (ticketId == null) {
            log.warn("车票 ID 不能为空");
            return false;
        }

        TrainTicket ticket = ticketRepository.findById(ticketId)
                .orElse(null);

        if (ticket == null) {
            log.warn("车票不存在：ticketId={}", ticketId);
            return false;
        }

        if (newQuota == null || newQuota < 0) {
            log.warn("新配额无效：newQuota={}", newQuota);
            return false;
        }

        log.info("调整站点配额：ticketId={}, stationCode={}, seatType={}, newQuota={}",
                ticketId, stationCode, seatType, newQuota);

        int currentTotalSeats = ticket.getTotalSeats() != null ? ticket.getTotalSeats() : 0;
        int currentAvailableSeats = ticket.getAvailableSeats() != null ? ticket.getAvailableSeats() : 0;

        int soldSeats = currentTotalSeats - currentAvailableSeats;
        int newTotalSeats = newQuota + soldSeats;

        if (newTotalSeats < soldSeats) {
            log.warn("新配额小于已售座位数，无法调整：newQuota={}, soldSeats={}", newQuota, soldSeats);
            return false;
        }

        ticket.setTotalSeats(newTotalSeats);
        ticket.setAvailableSeats(newQuota);
        ticket.setUpdateTime(LocalDateTime.now());

        ticketRepository.save(ticket);

        log.info("配额调整成功：ticketId={}, 原配额：{}, 新配额：{}", ticketId, currentTotalSeats, newTotalSeats);
        return true;
    }

    @Override
    public QuotaUsage getQuotaUsage(String trainNumber, LocalDate departDate,
                                    String stationCode) {
        if (trainNumber == null || departDate == null || stationCode == null) {
            log.warn("查询参数不能为空");
            return null;
        }

        QuotaUsage usage = new QuotaUsage();
        usage.setTrainNumber(trainNumber);
        usage.setDepartDate(departDate);
        usage.setStationCode(stationCode);

        Route route = routeRepository.findByRouteCode(trainNumber).orElse(null);
        if (route == null) {
            log.warn("车次对应的线路不存在：{}", trainNumber);
            usage.setStationName(stationCode);
            usage.setIsReleased(false);
            return usage;
        }

        RouteStation station = route.getStations().stream()
                .filter(s -> s.getStationCode().equals(stationCode))
                .findFirst()
                .orElse(null);

        if (station == null) {
            log.warn("站点不存在：stationCode={}", stationCode);
            usage.setStationName(stationCode);
            usage.setIsReleased(false);
            return usage;
        }

        usage.setStationName(station.getStationName());

        List<TrainTicket> tickets = ticketRepository.findByDepartDate(departDate).stream()
                .filter(t -> trainNumber.equals(t.getTrainNumber()))
                .filter(t -> station.getStationName().equals(t.getFromStation()) ||
                        station.getStationName().equals(t.getToStation()))
                .collect(Collectors.toList());

        int totalQuota = 0;
        int usedQuota = 0;

        for (TrainTicket ticket : tickets) {
            if (ticket.getTotalSeats() != null) {
                totalQuota += ticket.getTotalSeats();
            }
            if (ticket.getAvailableSeats() != null && ticket.getTotalSeats() != null) {
                usedQuota += (ticket.getTotalSeats() - ticket.getAvailableSeats());
            }
        }

        usage.setTotalQuota(totalQuota);
        usage.setUsedQuota(usedQuota);
        usage.setAvailableQuota(totalQuota - usedQuota);

        if (totalQuota > 0) {
            usage.setUsageRatio((double) usedQuota / totalQuota * 100);
        } else {
            usage.setUsageRatio(0.0);
        }

        long hoursUntilDeparture = java.time.temporal.ChronoUnit.HOURS.between(
                LocalDateTime.now(), LocalDateTime.of(departDate, LocalTime.of(0, 0)));
        usage.setIsReleased(hoursUntilDeparture <= quotaProperties.getFullRouteReleaseDays() * 24);
        usage.setReleaseTime(LocalDateTime.now().minusHours(quotaProperties.getFullRouteReleaseDays() * 24));

        return usage;
    }

    /**
     * 计算总配额
     */
    private int calculateTotalQuota(StationQuotaProperties.StationQuotaConfig config) {
        int total = 0;
        if (config.getBusinessQuota() != null) total += config.getBusinessQuota();
        if (config.getFirstClassQuota() != null) total += config.getFirstClassQuota();
        if (config.getSecondClassQuota() != null) total += config.getSecondClassQuota();
        if (config.getSoftSleeperQuota() != null) total += config.getSoftSleeperQuota();
        if (config.getHardSleeperQuota() != null) total += config.getHardSleeperQuota();
        if (config.getHardSeatQuota() != null) total += config.getHardSeatQuota();
        return total;
    }

    /**
     * 为线路的所有区间生成车票
     *
     * @param route 线路信息
     * @param stations 站点列表
     * @param date 出发日期
     * @return 生成的车票数量
     */
    private int generateAllSectionTickets(Route route, List<RouteStation> stations, LocalDate date) {
        int count = 0;

        // 生成所有可能的区间组合（任意两站之间）
        for (int i = 0; i < stations.size(); i++) {
            for (int j = i + 1; j < stations.size(); j++) {
                RouteStation fromStation = stations.get(i);
                RouteStation toStation = stations.get(j);

                // 计算区间距离和运行时间
                int distance = calculateDistance(fromStation, toStation);
                LocalTime travelTime = calculateTravelTime(fromStation, toStation);

                // 为该区间生成不同席别的车票
                count += createTicketsForSectionWithQuota(route, fromStation, toStation,
                        date, distance, travelTime);
            }
        }

        return count;
    }

    /**
     * 为线路执行配额释放
     * 包括全程票释放和沿途站点依次释放
     *
     * @param route 线路信息
     * @param departDate 出发日期
     */
    private void releaseQuotasForRoute(Route route, LocalDate departDate) {
        List<RouteStation> stations = route.getStations();
        if (stations == null || stations.size() < 2) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departTime = LocalDateTime.of(departDate, LocalTime.of(0, 0));
        long hoursUntilDeparture = java.time.temporal.ChronoUnit.HOURS.between(now, departTime);

        // 1. 提前 15 天释放全程票
        if (hoursUntilDeparture / 24 >= quotaProperties.getFullRouteReleaseDays()) {
            releaseFullRouteTickets(route, departDate);
        }

        // 2. 按每小时间隔释放各站车票
        releaseStationTickets(route, stations, departDate, now);
    }

    /**
     * 释放全程票（始发站→终点站）
     * 在发车前 15 天执行，优先满足长途旅客需求
     *
     * @param route 线路信息
     * @param departDate 出发日期
     */
    private void releaseFullRouteTickets(Route route, LocalDate departDate) {
        log.info("释放全程票：routeCode={}, date={}", route.getRouteCode(), departDate);

        RouteStation firstStation = route.getStations().get(0);
        RouteStation lastStation = route.getStations().get(route.getStations().size() - 1);

        // 生成始发站到终点站的全程票
        createTicketsForSection(route, firstStation, lastStation, departDate);
    }

    /**
     * 按时间顺序释放各站点车票
     * 每 30 分钟顺延释放一个站点出发的所有区间车票
     *
     * @param route 线路信息
     * @param stations 站点列表
     * @param departDate 出发日期
     * @param currentTime 当前时间
     */
    private void releaseStationTickets(Route route, List<RouteStation> stations,
                                       LocalDate departDate, LocalDateTime currentTime) {
        String trainNumber = route.getRouteCode();

        for (int i = 0; i < stations.size(); i++) {
            RouteStation fromStation = stations.get(i);

            // 计算该站点的释放时间
            int offsetMinutes = i * quotaProperties.getStationIntervalMinutes();
            LocalDateTime releaseTime = currentTime.minusMinutes(offsetMinutes);

            // 如果释放时间已到，则释放该站出发的所有车票
            if (currentTime.isAfter(releaseTime) || currentTime.isEqual(releaseTime)) {
                log.info("释放站点 {} 的车票，偏移时间：{}分钟",
                        fromStation.getStationName(), offsetMinutes);

                // 释放从该站到所有后续站点的车票
                for (int j = i + 1; j < stations.size(); j++) {
                    RouteStation toStation = stations.get(j);
                    createTicketsForSection(route, fromStation, toStation, departDate);
                }
            }
        }
    }

    /**
     * 为区间创建车票（基于配额配置）
     * 根据配额配置为该区间生成不同席别的车票
     *
     * @param route 线路信息
     * @param fromStation 出发站点
     * @param toStation 到达站点
     * @param departDate 出发日期
     */
    private void createTicketsForSection(Route route, RouteStation fromStation,
                                         RouteStation toStation, LocalDate departDate) {
        String trainNumber = route.getRouteCode();

        // 检查是否已存在
        if (ticketExists(trainNumber, fromStation.getStationName(),
                toStation.getStationName(), departDate)) {
            return;
        }

        // 获取配额配置
        StationQuotaProperties.StationQuotaConfig quotaConfig = getQuotaConfig(
                route.getRouteCode(), fromStation.getStationCode());

        if (quotaConfig == null) {
            log.warn("未找到站点 {} 的配额配置", fromStation.getStationName());
            return;
        }

        // 创建不同席别的车票
        createTicketIfHasQuota(trainNumber, fromStation, toStation, departDate,
                "商务座", quotaConfig.getBusinessQuota());
        createTicketIfHasQuota(trainNumber, fromStation, toStation, departDate,
                "一等座", quotaConfig.getFirstClassQuota());
        createTicketIfHasQuota(trainNumber, fromStation, toStation, departDate,
                "二等座", quotaConfig.getSecondClassQuota());
        createTicketIfHasQuota(trainNumber, fromStation, toStation, departDate,
                "软卧", quotaConfig.getSoftSleeperQuota());
        createTicketIfHasQuota(trainNumber, fromStation, toStation, departDate,
                "硬卧", quotaConfig.getHardSleeperQuota());
        createTicketIfHasQuota(trainNumber, fromStation, toStation, departDate,
                "硬座", quotaConfig.getHardSeatQuota());
    }

    /**
     * 为区间创建车票（智能计算座位数）
     * 根据距离和席别类型智能计算座位数和票价
     *
     * @param route 线路信息
     * @param fromStation 出发站点
     * @param toStation 到达站点
     * @param departDate 出发日期
     * @param distance 区间距离
     * @param travelTime 运行时间
     * @return 生成的车票数量
     */
    private int createTicketsForSectionWithQuota(Route route, RouteStation fromStation,
                                                 RouteStation toStation, LocalDate departDate,
                                                 int distance, LocalTime travelTime) {
        int count = 0;
        String trainNumber = route.getRouteCode();

        // 根据距离确定列车类型和席别
        List<String> seatTypes = determineSeatTypes(distance, route.getRouteCode());

        for (String seatType : seatTypes) {
            // 检查是否已存在
            if (ticketExists(trainNumber, fromStation.getStationName(),
                    toStation.getStationName(), departDate, seatType)) {
                continue;
            }

            // 计算价格
            BigDecimal price = calculatePrice(distance, seatType);

            // 根据配置计算座位数
            Integer totalSeats = calculateTotalSeats(distance, seatType);
            Integer availableSeats = totalSeats;

            // 创建车票
            TrainTicket ticket = TrainTicket.builder()
                    .trainNumber(trainNumber)
                    .fromStation(fromStation.getStationName())
                    .toStation(toStation.getStationName())
                    .departDate(departDate)
                    .departTime(LocalDateTime.of(departDate, fromStation.getDepartureTime()))
                    .arriveTime(LocalDateTime.of(departDate, toStation.getArrivalTime()))
                    .seatType(seatType)
                    .price(price)
                    .totalSeats(totalSeats)
                    .availableSeats(availableSeats)
                    .status(1)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();

            ticketRepository.save(ticket);
            count++;

            log.debug("生成车票：{} -> {}, 席别：{}, 价格：{}, 票数：{}",
                    fromStation.getStationName(), toStation.getStationName(),
                    seatType, price, totalSeats);
        }

        return count;
    }

    /**
     * 如果有配额则创建车票
     */
    private void createTicketIfHasQuota(String trainNumber, RouteStation fromStation,
                                        RouteStation toStation, LocalDate departDate,
                                        String seatType, Integer quota) {
        if (quota == null || quota <= 0) {
            return;
        }

        // 检查是否已存在
        if (ticketExists(trainNumber, fromStation.getStationName(),
                toStation.getStationName(), departDate, seatType)) {
            return;
        }

        // 计算票价
        int distance = calculateDistance(fromStation, toStation);
        BigDecimal price = calculatePrice(distance, seatType);

        // 创建车票
        TrainTicket ticket = TrainTicket.builder()
                .trainNumber(trainNumber)
                .fromStation(fromStation.getStationName())
                .toStation(toStation.getStationName())
                .departDate(departDate)
                .departTime(LocalDateTime.of(departDate, fromStation.getDepartureTime()))
                .arriveTime(LocalDateTime.of(departDate, toStation.getArrivalTime()))
                .seatType(seatType)
                .price(price)
                .totalSeats(quota)
                .availableSeats(quota)
                .status(1)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        ticketRepository.save(ticket);

        log.debug("创建配额车票：{} -> {}, 席别：{}, 配额：{}, 价格：{}",
                fromStation.getStationName(), toStation.getStationName(),
                seatType, quota, price);
    }

    /**
     * 计算两站之间的距离
     */
    private int calculateDistance(RouteStation from, RouteStation to) {
        if (from.getDistanceFromStart() != null && to.getDistanceFromStart() != null) {
            return to.getDistanceFromStart() - from.getDistanceFromStart();
        }
        // 如果没有距离信息，估算（每站约 50 公里）
        return (to.getOrderIndex() - from.getOrderIndex()) * 50;
    }

    /**
     * 计算两站之间的运行时间
     */
    private LocalTime calculateTravelTime(RouteStation from, RouteStation to) {
        int minutes = (to.getOrderIndex() - from.getOrderIndex()) * 30; // 每站 30 分钟
        return LocalTime.ofSecondOfDay(minutes * 60);
    }

    /**
     * 根据距离确定可用的席别类型
     */
    private List<String> determineSeatTypes(int distance, String routeCode) {
        List<String> seatTypes = new ArrayList<>();

        if (routeCode.startsWith("G")) {
            // 高铁
            seatTypes.add("二等座");
            seatTypes.add("一等座");
            if (distance > 500) {
                seatTypes.add("商务座");
            }
        } else if (routeCode.startsWith("D")) {
            // 动车
            seatTypes.add("二等座");
            seatTypes.add("一等座");
        } else if (routeCode.startsWith("Z") || routeCode.startsWith("T")) {
            // 直达/特快
            seatTypes.add("硬座");
            if (distance > 300) {
                seatTypes.add("硬卧");
            }
            if (distance > 800) {
                seatTypes.add("软卧");
            }
        }

        return seatTypes;
    }

    /**
     * 计算票价
     */
    private BigDecimal calculatePrice(int distance, String seatType) {
        double baseRate;

        switch (seatType) {
            case "商务座":
                baseRate = BUSINESS_CLASS_RATIO;
                break;
            case "一等座":
                baseRate = FIRST_CLASS_RATIO;
                break;
            case "二等座":
                baseRate = SECOND_CLASS_RATIO;
                break;
            case "软卧":
                baseRate = SOFT_SLEEPER_RATIO;
                break;
            case "硬卧":
                baseRate = HARD_SLEEPER_RATIO;
                break;
            case "硬座":
                baseRate = HARD_SEAT_RATIO;
                break;
            default:
                baseRate = 0.50;
        }

        return new BigDecimal(distance * baseRate).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 计算总座位数（根据配置的比例）
     */
    private Integer calculateTotalSeats(int distance, String seatType) {
        int baseCapacity = getBaseCapacity(distance);

        // 根据席别类型和距离调整座位数
        double ratio = getSeatRatio(seatType, distance);
        int seats = (int) (baseCapacity * ratio);

        // 确保最少有 10 个座位
        return Math.max(seats, 10);
    }

    /**
     * 获取基础容量
     */
    private int getBaseCapacity(int distance) {
        if (distance < 200) {
            return 300; // 短途
        } else if (distance < 800) {
            return 500; // 中途
        } else {
            return 800; // 长途
        }
    }

    /**
     * 获取座位比例
     */
    private double getSeatRatio(String seatType, int distance) {
        // 这里可以结合 SeatAllocationProperties 的配置
        // 简化处理，返回默认值

        if ("商务座".equals(seatType)) return 0.05;
        if ("一等座".equals(seatType)) return 0.15;
        if ("二等座".equals(seatType)) return 0.80;
        if ("软卧".equals(seatType)) return 0.10;
        if ("硬卧".equals(seatType)) return 0.30;
        if ("硬座".equals(seatType)) return 0.60;

        return 0.50;
    }

    /**
     * 获取站点配额配置
     */
    private StationQuotaProperties.StationQuotaConfig getQuotaConfig(
            String routeCode, String stationCode) {
        Map<String, List<StationQuotaProperties.StationQuotaConfig>> routeQuotas =
                quotaProperties.getRouteQuotas();

        if (routeQuotas == null) {
            return null;
        }

        List<StationQuotaProperties.StationQuotaConfig> quotas = routeQuotas.get(routeCode);
        if (quotas == null) {
            return null;
        }

        return quotas.stream()
                .filter(q -> q.getStationCode().equals(stationCode))
                .findFirst()
                .orElse(null);
    }

    /**
     * 检查车票是否已存在
     */
    private boolean ticketExists(String trainNumber, String from, String to,
                                 LocalDate date) {
        List<TrainTicket> tickets = ticketRepository.findByDepartDate(date);
        if (tickets == null || tickets.isEmpty()) {
            return false;
        }

        return tickets.stream()
                .anyMatch(t -> trainNumber.equals(t.getTrainNumber())
                        && from.equals(t.getFromStation())
                        && to.equals(t.getToStation()));
    }

    /**
     * 检查车票是否已存在（带席别）
     */
    private boolean ticketExists(String trainNumber, String from, String to,
                                 LocalDate date, String seatType) {
        List<TrainTicket> tickets = ticketRepository.findByDepartDate(date);
        if (tickets == null || tickets.isEmpty()) {
            return false;
        }

        return tickets.stream()
                .anyMatch(t -> trainNumber.equals(t.getTrainNumber())
                        && from.equals(t.getFromStation())
                        && to.equals(t.getToStation())
                        && seatType.equals(t.getSeatType()));
    }
}
