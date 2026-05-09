package com.example.application.route.service;

import com.example.common.enums.ErrorCode;
import com.example.common.exception.BusinessException;
import com.example.domain.route.entity.Route;
import com.example.domain.route.entity.TrainInfo;
import com.example.domain.route.repository.RouteRepository;
import com.example.domain.route.service.RouteManageService;
import com.example.domain.route.vo.RouteStation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

 /**
 * 路线管理服务实现类
 * <p>提供路线创建、更新、删除、查询以及车次信息管理等功能</p>
 *
 * @author lifei
 * @date 2026/3/17
 */
@Service
@RequiredArgsConstructor
public class RouteManageServiceImpl implements RouteManageService {

    private final RouteRepository routeRepository;

     /**
      * 创建新路线
      * <p>检查路线编码是否已存在，创建路线并设置默认状态</p>
      *
      * @param routeCode 路线编码（唯一标识）
      * @param routeName 路线名称
      * @param stations 路线包含的站点列表
      * @return 保存后的路线实体
      * @throws BusinessException 当路线编码已存在时抛出
      */
     @Override
    @Transactional(rollbackFor = Exception.class)
    public Route createRoute(String routeCode, String routeName, List<RouteStation> stations) {
         // 检查路线编码是否已存在
        if (routeRepository.existsByRouteCode(routeCode)) {
            throw new BusinessException(ErrorCode.ROUTE_ALREADY_EXISTS.getCode(),
                    ErrorCode.ROUTE_ALREADY_EXISTS.getMessage());
        }

         // 构建路线对象
        Route route = Route.builder()
                .routeCode(routeCode)
                .routeName(routeName)
                .stations(stations)
                .status(1)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        return routeRepository.save(route);
    }

     /**
      * 更新路线信息
      * <p>根据路线 ID 更新路线名称和站点信息</p>
      *
      * @param routeId 路线 ID
      * @param routeName 新的路线名称
      * @param stations 新的站点列表
      * @return 更新后的路线实体
      * @throws BusinessException 当路线不存在时抛出
      */
     @Override
    @Transactional(rollbackFor = Exception.class)
    public Route updateRoute(Long routeId, String routeName, List<RouteStation> stations) {
         // 查询路线是否存在
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROUTE_NOT_FOUND.getCode(),
                        ErrorCode.ROUTE_NOT_FOUND.getMessage()));

         // 更新路线信息
        route.setRouteName(routeName);
        route.setStations(stations);
        route.setUpdateTime(LocalDateTime.now());

        return routeRepository.save(route);
    }

     /**
      * 删除路线
      * <p>根据路线 ID 删除路线信息</p>
      *
      * @param routeId 路线 ID
      */
     @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoute(Long routeId) {
        routeRepository.deleteById(routeId);
    }

     /**
      * 获取路线详情
      * <p>根据路线 ID 查询完整的路线信息</p>
      *
      * @param routeId 路线 ID
      * @return 路线实体
      * @throws BusinessException 当路线不存在时抛出
      */
     @Override
    public Route getRouteDetail(Long routeId) {
        return routeRepository.findById(routeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROUTE_NOT_FOUND.getCode(),
                        ErrorCode.ROUTE_NOT_FOUND.getMessage()));
    }

     /**
      * 获取所有路线
      * <p>查询系统中的全部路线信息</p>
      *
      * @return 路线列表
      */
     @Override
    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

     /**
      * 为路线添加车次信息
      * <p>创建新的车次信息，设置默认的运营日期和运行周期</p>
      *
      * @param routeId 路线 ID
      * @param trainNumber 车次编号（如 G1234）
      * @param trainType 车次类型（如高铁、动车、普快等）
      * @return 保存后的车次信息实体
      * @throws BusinessException 当路线不存在时抛出
      */
     @Override
    @Transactional(rollbackFor = Exception.class)
    public TrainInfo addTrainInfo(Long routeId, String trainNumber, String trainType) {
        routeRepository.findById(routeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROUTE_NOT_FOUND.getCode(),
                        ErrorCode.ROUTE_NOT_FOUND.getMessage()));

         // 构建车次信息对象
        TrainInfo trainInfo = TrainInfo.builder()
                .routeId(routeId)
                .trainNumber(trainNumber)
                .trainType(trainType)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(3))
                .runDays("1111111")
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        return routeRepository.saveTrainInfo(trainInfo);
    }

     /**
      * 更新车次运行计划
      * <p>修改车次的运行日期配置</p>
      *
      * @param trainId 车次 ID
      * @param runDays 运行日期配置（7 位二进制字符串，如"1111111"表示每天运行，"1010101"表示工作日运行）
      * @throws BusinessException 当车次信息不存在时抛出
      */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTrainSchedule(Long trainId, String runDays) {
        var trainInfo = routeRepository.findTrainInfoById(trainId)
                .orElseThrow(() -> new BusinessException("车次信息不存在"));

        trainInfo.setRunDays(runDays);
        trainInfo.setUpdateTime(LocalDateTime.now());
        routeRepository.saveTrainInfo(trainInfo);
    }
}
