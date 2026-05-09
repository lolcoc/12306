package com.example.interfaces.passenger.controller;

import com.example.application.passenger.service.PassengerServiceImpl;
import com.example.common.base.Result;
import com.example.domain.passenger.entity.Passenger;
import com.example.interfaces.passenger.dto.AddPassengerRequest;
import com.example.interfaces.passenger.dto.UpdatePassengerRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 乘客管理控制器
 * <p>
 * 提供乘客信息的增删改查功能
 * </p>
 *
 * @author lifei
 * @date 2026/3/19
 */
@Tag(name = "乘客管理")
@RestController
@RequestMapping("/api/passengers")
@RequiredArgsConstructor
public class PassengerController {

    private final PassengerServiceImpl passengerService;

    /**
     * 获取当前用户的乘客列表
     *
     * @param userId 用户 ID（从 Authorization 请求头获取）
     * @return 乘客列表
     */
    @Operation(summary = "获取乘客列表")
    @GetMapping
    public Result<List<Passenger>> getPassengers(@RequestHeader("Authorization") String userId) {
        List<Passenger> passengers = passengerService.getPassengersByUserId(Long.parseLong(userId));
        return Result.success(passengers);
    }

    /**
     * 根据 ID 获取乘客详情
     *
     * @param id 乘客 ID
     * @param userId 用户 ID
     * @return 乘客详情
     */
    @Operation(summary = "获取乘客详情")
    @GetMapping("/{id}")
    public Result<Passenger> getPassenger(
            @PathVariable Long id,
            @RequestHeader("Authorization") String userId) {
        Passenger passenger = passengerService.getPassengerById(id, Long.parseLong(userId));
        return Result.success(passenger);
    }

    /**
     * 添加乘客
     *
     * @param request 添加乘客请求
     * @param userId 用户 ID
     * @return 添加后的乘客信息
     */
    @Operation(summary = "添加乘客")
    @PostMapping
    public Result<Passenger> addPassenger(
            @Valid @RequestBody AddPassengerRequest request,
            @RequestHeader("Authorization") String userId) {

        Passenger passenger = new Passenger();
        passenger.setPassengerName(request.getPassengerName());
        passenger.setIdType(request.getIdType());
        passenger.setIdNumber(request.getIdNumber());
        passenger.setPhone(request.getPhone());
        passenger.setPassengerType(request.getPassengerType());

        Passenger saved = passengerService.addPassenger(passenger, Long.parseLong(userId));
        return Result.success(saved);
    }

    /**
     * 更新乘客信息
     *
     * @param id 乘客 ID
     * @param request 更新请求
     * @param userId 用户 ID
     * @return 更新后的乘客信息
     */
    @Operation(summary = "更新乘客")
    @PutMapping("/{id}")
    public Result<Passenger> updatePassenger(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePassengerRequest request,
            @RequestHeader("Authorization") String userId) {

        Passenger passenger = new Passenger();
        passenger.setPassengerName(request.getPassengerName());
        passenger.setIdType(request.getIdType());
        passenger.setIdNumber(request.getIdNumber());
        passenger.setPhone(request.getPhone());
        passenger.setPassengerType(request.getPassengerType());

        Passenger updated = passengerService.updatePassenger(passenger, id, Long.parseLong(userId));
        return Result.success(updated);
    }

    /**
     * 删除乘客
     *
     * @param id 乘客 ID
     * @param userId 用户 ID
     */
    @Operation(summary = "删除乘客")
    @DeleteMapping("/{id}")
    public Result<Void> deletePassenger(
            @PathVariable Long id,
            @RequestHeader("Authorization") String userId) {
        passengerService.deletePassenger(id, Long.parseLong(userId));
        return Result.success(null);
    }
}