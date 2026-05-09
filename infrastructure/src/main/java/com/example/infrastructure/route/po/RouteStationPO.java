package com.example.infrastructure.route.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalTime;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Data
@TableName("t_route_station")
public class RouteStationPO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long routeId;
    private Long stationId;
    private String stationCode;
    private String stationName;
    private Integer orderIndex;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    private Integer stayDuration;
    private Integer distanceFromStart;
}
