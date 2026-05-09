package com.example.interfaces.route.controller;

import com.example.common.base.Result;
import com.example.domain.route.entity.Route;
import com.example.domain.route.entity.TrainInfo;
import com.example.domain.route.service.RouteManageService;
import com.example.domain.route.vo.RouteStation;
import com.example.interfaces.route.dto.CreateRouteDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Tag(name = "线路管理")
@RestController
@RequestMapping("/api/route")
@RequiredArgsConstructor
public class RouteController {

    private final RouteManageService routeManageService;

    @Operation(summary = "创建线路")
    @PostMapping
    public Result<Route> createRoute(@Valid @RequestBody CreateRouteDTO dto) {
        List<RouteStation> stations = dto.getStations().stream()
                .map(s -> RouteStation.builder()
                        .stationId(s.getStationId())
                        .stationCode(s.getStationCode())
                        .stationName(s.getStationName())
                        .orderIndex(s.getOrderIndex())
                        .arrivalTime(s.getArrivalTime() != null ? LocalTime.parse(s.getArrivalTime()) : null)
                        .departureTime(s.getDepartureTime() != null ? LocalTime.parse(s.getDepartureTime()) : null)
                        .stayDuration(s.getStayDuration())
                        .distanceFromStart(s.getDistanceFromStart())
                        .build())
                .collect(Collectors.toList());

        Route route = routeManageService.createRoute(
                dto.getRouteCode(), dto.getRouteName(), stations);
        return Result.success(route);
    }

    @Operation(summary = "更新线路")
    @PutMapping("/{routeId}")
    public Result<Route> updateRoute(
            @PathVariable Long routeId,
            @Valid @RequestBody CreateRouteDTO dto) {

        List<RouteStation> stations = dto.getStations().stream()
                .map(s -> RouteStation.builder()
                        .stationId(s.getStationId())
                        .stationCode(s.getStationCode())
                        .stationName(s.getStationName())
                        .orderIndex(s.getOrderIndex())
                        .arrivalTime(s.getArrivalTime() != null ? LocalTime.parse(s.getArrivalTime()) : null)
                        .departureTime(s.getDepartureTime() != null ? LocalTime.parse(s.getDepartureTime()) : null)
                        .stayDuration(s.getStayDuration())
                        .distanceFromStart(s.getDistanceFromStart())
                        .build())
                .collect(Collectors.toList());

        Route route = routeManageService.updateRoute(routeId, dto.getRouteName(), stations);
        return Result.success(route);
    }

    @Operation(summary = "删除线路")
    @DeleteMapping("/{routeId}")
    public Result<Void> deleteRoute(@PathVariable Long routeId) {
        routeManageService.deleteRoute(routeId);
        return Result.success();
    }

    @Operation(summary = "获取线路详情")
    @GetMapping("/{routeId}")
    public Result<Route> getRouteDetail(@PathVariable Long routeId) {
        Route route = routeManageService.getRouteDetail(routeId);
        return Result.success(route);
    }

    @Operation(summary = "获取所有线路")
    @GetMapping
    public Result<List<Route>> getAllRoutes() {
        List<Route> routes = routeManageService.getAllRoutes();
        return Result.success(routes);
    }

    @Operation(summary = "添加车次信息")
    @PostMapping("/{routeId}/train")
    public Result<TrainInfo> addTrainInfo(
            @PathVariable Long routeId,
            @RequestParam String trainNumber,
            @RequestParam String trainType) {

        TrainInfo trainInfo = routeManageService.addTrainInfo(routeId, trainNumber, trainType);
        return Result.success(trainInfo);
    }

    @Operation(summary = "更新车次运行日期")
    @PutMapping("/train/{trainId}")
    public Result<Void> updateTrainSchedule(
            @PathVariable Long trainId,
            @RequestParam String runDays) {

        routeManageService.updateTrainSchedule(trainId, runDays);
        return Result.success();
    }
}
