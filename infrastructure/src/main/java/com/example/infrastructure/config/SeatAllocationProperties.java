package com.example.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 座位配置属性
 *
 * @author lifei
 * @date 2026/3/17
 */
@Data
@Component
@ConfigurationProperties(prefix = "ticket.seat")
public class SeatAllocationProperties {

    /**
     * 不同区间的座位分配比例配置
     * key: 区间类型 (short/medium/long)
     * value: 各席别比例
     */
    private Map<String, SeatRatioConfig> ratios;

    /**
     * 座位比例配置
     */
    @Data
    public static class SeatRatioConfig {
        /**
         * 商务座比例
         */
        private Double businessRatio = 0.05;

        /**
         * 一等座比例
         */
        private Double firstClassRatio = 0.15;

        /**
         * 二等座比例
         */
        private Double secondClassRatio = 0.80;

        /**
         * 软卧比例
         */
        private Double softSleeperRatio = 0.10;

        /**
         * 硬卧比例
         */
        private Double hardSleeperRatio = 0.30;

        /**
         * 硬座比例
         */
        private Double hardSeatRatio = 0.60;
    }
}
