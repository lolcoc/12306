package com.example.domain.route.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

/**
 * 路线站点视图对象
 * <p>
 * 表示列车运行线路中的一个站点信息
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteStation {
    /**
     * 站点 ID
     */
    private Long stationId;
    /**
     * 站点编码
     */
    private String stationCode;
    /**
     * 站点名称
     */
    private String stationName;
    /**
     * 站点顺序索引（从 0 开始）
     */
    private Integer orderIndex;
    /**
     * 到达时间
     */
    private LocalTime arrivalTime;
    /**
     * 发车时间
     */
    private LocalTime departureTime;
    /**
     * 停留时长（分钟）
     */
    private Integer stayDuration;
    /**
     * 距离起点的里程数（公里）
     */
    private Integer distanceFromStart;
}
