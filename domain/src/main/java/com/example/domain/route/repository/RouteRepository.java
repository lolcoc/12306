package com.example.domain.route.repository;

import com.example.domain.route.entity.Route;
import com.example.domain.route.entity.TrainInfo;

import java.util.List;
import java.util.Optional;

/**
 * 路线数据访问接口
 * <p>
 * 定义了路线和车次信息的持久化操作，由基础设施层实现
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
public interface RouteRepository {
    /**
     * 根据 ID 查询路线
     *
     * @param id 路线 ID
     * @return 路线对象（可能为空）
     */
    Optional<Route> findById(Long id);

    /**
     * 根据路线编码查询路线
     *
     * @param routeCode 路线编码
     * @return 路线对象（可能为空）
     */
    Optional<Route> findByRouteCode(String routeCode);

    /**
     * 查询所有路线
     *
     * @return 路线列表
     */
    List<Route> findAll();

    /**
     * 保存路线
     *
     * @param route 路线对象
     * @return 保存后的路线对象
     */
    Route save(Route route);

    /**
     * 根据 ID 删除路线
     *
     * @param id 路线 ID
     */
    void deleteById(Long id);

    /**
     * 判断路线编码是否存在
     *
     * @param routeCode 路线编码
     * @return 是否存在
     */
    boolean existsByRouteCode(String routeCode);

    /**
     * 根据 ID 查询车次信息
     *
     * @param id 车次 ID
     * @return 车次信息（可能为空）
     */
    Optional<TrainInfo> findTrainInfoById(Long id);

    /**
     * 根据路线 ID 查询车次信息列表
     *
     * @param routeId 路线 ID
     * @return 车次信息列表
     */
    List<TrainInfo> findTrainInfoByRouteId(Long routeId);

    /**
     * 保存车次信息
     *
     * @param trainInfo 车次信息对象
     * @return 保存后的车次信息对象
     */
    TrainInfo saveTrainInfo(TrainInfo trainInfo);
}
