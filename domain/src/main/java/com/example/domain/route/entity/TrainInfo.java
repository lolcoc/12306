package com.example.domain.route.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 列车信息实体类
 * <p>
 * 表示具体车次的运行信息，包括运行日期、车型等
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainInfo {
    /**
     * 车次 ID
     */
    private Long id;
    /**
     * 车次号（如 G1、K234）
     */
    private String trainNumber;
    /**
     * 所属路线 ID
     */
    private Long routeId;
    /**
     * 列车类型（如高铁、动车、普快等）
     */
    private String trainType;
    /**
     * 开始运营日期
     */
    private LocalDate startDate;
    /**
     * 结束运营日期
     */
    private LocalDate endDate;
    /**
     * 运行周期（二进制位表示周一至周日）
     */
    private String runDays;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
