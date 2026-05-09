package com.example.interfaces.ticket.controller;

import com.example.common.base.Result;
import com.example.domain.order.entity.Order;
import com.example.domain.ticket.service.TicketGrabService;
import com.example.domain.ticket.vo.GrabTicketRequest;
import com.example.interfaces.ticket.dto.GrabTicketDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 票务管理控制器
 * <p>
 * 提供车票抢购、取消、余票查询等 HTTP 接口
 * </p>
 *
 * @author lifei
 * @date 2026/3/17
 */
@Tag(name = "票务管理")
@RestController
@RequestMapping("/api/ticket")
@RequiredArgsConstructor
public class TicketController {

    private final TicketGrabService ticketGrabService;

    /**
     * 抢票接口
     *
     * @param userId 用户 ID（从请求头获取）
     * @param dto 抢票请求 DTO
     * @return 订单信息
     */
    @Operation(summary = "抢票")
    @PostMapping("/grab")
    public Result<Order> grabTicket(
            @RequestHeader("Authorization") String userId,
            @Valid @RequestBody GrabTicketDTO dto) {

        GrabTicketRequest request = GrabTicketRequest.builder()
                .trainNumber(dto.getTrainNumber())
                .fromStation(dto.getFromStation())
                .toStation(dto.getToStation())
                .departDate(dto.getDepartDate())
                .seatType(dto.getSeatType())
                .passengerIds(dto.getPassengerIds())
                .seatRequirement(dto.getSeatRequirement())
                .build();

        Order order = ticketGrabService.grabTicket(request, userId);
        return Result.success(order);
    }

    /**
     * 取消抢票接口
     *
     * @param orderId 订单 ID
     * @return 操作结果
     */
    @Operation(summary = "取消抢票")
    @PostMapping("/cancel/{orderId}")
    public Result<Void> cancelGrab(@PathVariable String orderId) {
        ticketGrabService.cancelGrab(orderId);
        return Result.success();
    }

    /**
     * 查询余票接口
     *
     * @param trainNumber 车次号
     * @param fromStation 出发站
     * @param toStation 到达站
     * @param seatType 座位类型
     * @param count 需要的座位数量
     * @return 是否有足够余票
     */
    @Operation(summary = "查询余票")
    @GetMapping("/inventory")
    public Result<Boolean> checkInventory(
            @RequestParam String trainNumber,
            @RequestParam String fromStation,
            @RequestParam String toStation,
            @RequestParam String seatType,
            @RequestParam Integer count) {

        boolean available = ticketGrabService.checkInventory(
                trainNumber, fromStation, toStation, seatType, count);
        return Result.success(available);
    }
}
