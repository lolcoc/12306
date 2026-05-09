package com.example.infrastructure.route.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.exception.BusinessException;
import com.example.common.util.BeanConvertUtil;
import com.example.domain.route.entity.Route;
import com.example.domain.route.entity.TrainInfo;
import com.example.domain.route.repository.RouteRepository;
import com.example.domain.route.vo.RouteStation;
import com.example.infrastructure.route.mapper.RouteMapper;
import com.example.infrastructure.route.mapper.RouteStationMapper;
import com.example.infrastructure.route.mapper.TrainInfoMapper;
import com.example.infrastructure.route.po.RoutePO;
import com.example.infrastructure.route.po.RouteStationPO;
import com.example.infrastructure.route.po.TrainInfoPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author lifei
 * @date 2026/3/16
 */
@Component
@RequiredArgsConstructor
public class RouteRepositoryImpl implements RouteRepository {

    private final RouteMapper routeMapper;
    private final RouteStationMapper routeStationMapper;
    private final TrainInfoMapper trainInfoMapper;

    @Override
    public Optional<Route> findById(Long id) {
        RoutePO routePO = routeMapper.selectById(id);
        if (routePO == null) {
            return Optional.empty();
        }
        Route route = BeanConvertUtil.convert(routePO, Route.class);
        List<RouteStation> stations = getRouteStations(id);
        route.setStations(stations);
        return Optional.of(route);
    }

    @Override
    public Optional<Route> findByRouteCode(String routeCode) {
        LambdaQueryWrapper<RoutePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoutePO::getRouteCode, routeCode);
        RoutePO routePO = routeMapper.selectOne(wrapper);
        if (routePO == null) {
            return Optional.empty();
        }
        Route route = BeanConvertUtil.convert(routePO, Route.class);
        List<RouteStation> stations = getRouteStations(routePO.getId());
        route.setStations(stations);
        return Optional.of(route);
    }

    @Override
    public List<Route> findAll() {
        List<RoutePO> routePOs = routeMapper.selectList(null);
        return routePOs.stream().map(routePO -> {
            Route route = BeanConvertUtil.convert(routePO, Route.class);
            List<RouteStation> stations = getRouteStations(routePO.getId());
            route.setStations(stations);
            return route;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Route save(Route route) {
        RoutePO routePO = BeanConvertUtil.convert(route, RoutePO.class);
        if (route.getId() == null) {
            routeMapper.insert(routePO);
            saveRouteStations(routePO.getId(), route.getStations());
        } else {
            routeMapper.updateById(routePO);
            routeStationMapper.delete(new LambdaQueryWrapper<RouteStationPO>()
                    .eq(RouteStationPO::getRouteId, route.getId()));
            saveRouteStations(routePO.getId(), route.getStations());
        }
        return findById(routePO.getId()).orElseThrow(() ->
                new BusinessException("线路保存失败"));
    }

    @Override
    public void deleteById(Long id) {
        routeStationMapper.delete(new LambdaQueryWrapper<RouteStationPO>()
                .eq(RouteStationPO::getRouteId, id));
        routeMapper.deleteById(id);
    }

    @Override
    public boolean existsByRouteCode(String routeCode) {
        LambdaQueryWrapper<RoutePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoutePO::getRouteCode, routeCode);
        return routeMapper.selectCount(wrapper) > 0;
    }

    @Override
    public Optional<TrainInfo> findTrainInfoById(Long id) {
        TrainInfoPO trainInfoPO = trainInfoMapper.selectById(id);
        return Optional.ofNullable(BeanConvertUtil.convert(trainInfoPO, TrainInfo.class));
    }

    @Override
    public List<TrainInfo> findTrainInfoByRouteId(Long routeId) {
        LambdaQueryWrapper<TrainInfoPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainInfoPO::getRouteId, routeId);
        List<TrainInfoPO> trainInfoPOs = trainInfoMapper.selectList(wrapper);
        return BeanConvertUtil.convertList(trainInfoPOs, TrainInfo.class);
    }

    @Override
    public TrainInfo saveTrainInfo(TrainInfo trainInfo) {
        TrainInfoPO trainInfoPO = BeanConvertUtil.convert(trainInfo, TrainInfoPO.class);
        if (trainInfo.getId() == null) {
            trainInfoMapper.insert(trainInfoPO);
        } else {
            trainInfoMapper.updateById(trainInfoPO);
        }
        return BeanConvertUtil.convert(trainInfoPO, TrainInfo.class);
    }

    private List<RouteStation> getRouteStations(Long routeId) {
        LambdaQueryWrapper<RouteStationPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RouteStationPO::getRouteId, routeId)
                .orderByAsc(RouteStationPO::getOrderIndex);
        List<RouteStationPO> stationPOs = routeStationMapper.selectList(wrapper);
        return BeanConvertUtil.convertList(stationPOs, RouteStation.class);
    }

    private void saveRouteStations(Long routeId, List<RouteStation> stations) {
        for (RouteStation station : stations) {
            RouteStationPO stationPO = BeanConvertUtil.convert(station, RouteStationPO.class);
            stationPO.setRouteId(routeId);
            routeStationMapper.insert(stationPO);
        }
    }
}