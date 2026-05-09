package com.example.domain.route.service;

import com.example.domain.route.entity.Route;
import com.example.domain.route.entity.TrainInfo;
import com.example.domain.route.vo.RouteStation;

import java.util.List;

/**
 * 路线管理服务接口
 * <p>
 * 提供路线的创建、修改、删除以及车次管理功能
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
public interface RouteManageService {
    /**
     * 创建新路线
     *
     * @param routeCode 路线编码
     * @param routeName 路线名称
     * @param stations 途经站点列表
     * @return 创建后的路线对象
     */
    Route createRoute(String routeCode, String routeName, List<RouteStation> stations);

    /**
     * 更新路线信息
     *
     * @param routeId 路线 ID
     * @param routeName 路线名称
     * @param stations 途经站点列表
     * @return 更新后的路线对象
     */
    Route updateRoute(Long routeId, String routeName, List<RouteStation> stations);

    /**
     * 删除路线
     *
     * @param routeId 路线 ID
     */
    void deleteRoute(Long routeId);

    /**
     * 获取路线详情
     *
     * @param routeId 路线 ID
     * @return 路线详情
     */
    Route getRouteDetail(Long routeId);

    /**
     * 获取所有路线列表
     *
     * @return 路线列表
     */
    List<Route> getAllRoutes();

    /**
     * 添加车次信息
     *
     * @param routeId 路线 ID
     * @param trainNumber 车次号
     * @param trainType 列车类型
     * @return 创建后的车次信息
     */
    TrainInfo addTrainInfo(Long routeId, String trainNumber, String trainType);

    /**
     * 更新车次运行时间
     *
     * @param trainId 车次 ID
     * @param runDays 运行周期
     */
    void updateTrainSchedule(Long trainId, String runDays);
}