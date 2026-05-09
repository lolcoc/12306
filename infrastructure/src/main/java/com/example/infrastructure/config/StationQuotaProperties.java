package com.example.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 站点车票配额配置属性
 *
 * @author lifei
 * @date 2026/3/17
 */
@Data
@Component
@ConfigurationProperties(prefix = "ticket.station")
public class StationQuotaProperties {

    /**
     * 是否启用站点配额管理
     */
    private boolean enabled = true;

    /**
     * 全程票释放时间（提前天数）
     */
    private Integer fullRouteReleaseDays = 15;

    /**
     * 站点间隔时间（分钟）
     */
    private Integer stationIntervalMinutes = 30;

    /**
     * 收益最大化调整开始时间（提前天数）
     */
    private Integer revenueOptimizeDays = 3;

    /**
     * 不同线路的站点配额配置
     * key: 线路编码
     * value: 站点配额列表
     */
    private Map<String, List<StationQuotaConfig>> routeQuotas;

    /**
     * 席位类型配置
     */
    private Map<String, SeatTypeConfig> seatTypes;

    /**
     * 站点配额配置
     */
    @Data
    public static class StationQuotaConfig {
        /**
         * 站点编码
         */
        private String stationCode;

        /**
         * 站点名称
         */
        private String stationName;

        /**
         * 站点顺序索引
         */
        private Integer orderIndex;

        /**
         * 商务座配额
         */
        private Integer businessQuota = 0;

        /**
         * 一等座配额
         */
        private Integer firstClassQuota = 0;

        /**
         * 二等座配额
         */
        private Integer secondClassQuota = 0;

        /**
         * 软卧配额
         */
        private Integer softSleeperQuota = 0;

        /**
         * 硬卧配额
         */
        private Integer hardSleeperQuota = 0;

        /**
         * 硬座配额
         */
        private Integer hardSeatQuota = 0;

        /**
         * 释放时间偏移（分钟，相对于始发站）
         */
        private Integer releaseOffsetMinutes = 0;

        /**
         * 是否为重点站点（优先保障）
         */
        private Boolean isKeyStation = false;
    }

    /**
     * 席位类型配置
     */
    @Data
    public static class SeatTypeConfig {
        /**
         * 席位类型名称
         */
        private String name;

        /**
         * 基础价格系数
         */
        private Double priceFactor = 1.0;

        /**
         * 总座位数
         */
        private Integer totalCapacity = 100;

        /**
         * 最小保留座位数
         */
        private Integer minReservedSeats = 10;

        /**
         * 是否允许超售
         */
        private Boolean allowOverdraft = false;

        /**
         * 超售比例
         */
        private Double overdraftRatio = 0.0;
    }

    @jakarta.annotation.PostConstruct
    public void init() {
        if (seatTypes == null || seatTypes.isEmpty()) {
            seatTypes = new java.util.HashMap<>();

            SeatTypeConfig businessClass = new SeatTypeConfig();
            businessClass.setName("商务座");
            businessClass.setPriceFactor(1.75);
            businessClass.setTotalCapacity(10);
            businessClass.setMinReservedSeats(2);
            businessClass.setAllowOverdraft(false);
            businessClass.setOverdraftRatio(0.0);
            seatTypes.put("商务座", businessClass);

            SeatTypeConfig firstClass = new SeatTypeConfig();
            firstClass.setName("一等座");
            firstClass.setPriceFactor(0.93);
            firstClass.setTotalCapacity(50);
            firstClass.setMinReservedSeats(5);
            firstClass.setAllowOverdraft(false);
            firstClass.setOverdraftRatio(0.0);
            seatTypes.put("一等座", firstClass);

            SeatTypeConfig secondClass = new SeatTypeConfig();
            secondClass.setName("二等座");
            secondClass.setPriceFactor(0.55);
            secondClass.setTotalCapacity(200);
            secondClass.setMinReservedSeats(10);
            secondClass.setAllowOverdraft(true);
            secondClass.setOverdraftRatio(0.05);
            seatTypes.put("二等座", secondClass);

            SeatTypeConfig softSleeper = new SeatTypeConfig();
            softSleeper.setName("软卧");
            softSleeper.setPriceFactor(0.68);
            softSleeper.setTotalCapacity(40);
            softSleeper.setMinReservedSeats(5);
            softSleeper.setAllowOverdraft(false);
            softSleeper.setOverdraftRatio(0.0);
            seatTypes.put("软卧", softSleeper);

            SeatTypeConfig hardSleeper = new SeatTypeConfig();
            hardSleeper.setName("硬卧");
            hardSleeper.setPriceFactor(0.43);
            hardSleeper.setTotalCapacity(120);
            hardSleeper.setMinReservedSeats(10);
            hardSleeper.setAllowOverdraft(true);
            hardSleeper.setOverdraftRatio(0.03);
            seatTypes.put("硬卧", hardSleeper);

            SeatTypeConfig hardSeat = new SeatTypeConfig();
            hardSeat.setName("硬座");
            hardSeat.setPriceFactor(0.25);
            hardSeat.setTotalCapacity(180);
            hardSeat.setMinReservedSeats(15);
            hardSeat.setAllowOverdraft(false);
            hardSeat.setOverdraftRatio(0.0);
            seatTypes.put("硬座", hardSeat);
        }
    }
}
