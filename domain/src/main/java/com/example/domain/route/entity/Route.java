package com.example.domain.route.entity;

import com.example.domain.route.vo.RouteStation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 路线实体类
 * <p>
 * 表示列车的运行线路，包含多个站点信息
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Route {
    /**
     * 路线 ID
     */
    private Long id;
    /**
     * 路线编码（唯一标识）
     */
    private String routeCode;
    /**
     * 路线名称
     */
    private String routeName;
    /**
     * 途经站点列表（按顺序）
     */
    private List<RouteStation> stations;
    /**
     * 路线状态：0-停用，1-启用
     */
    private Integer status;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}