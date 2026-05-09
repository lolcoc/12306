package com.example.interfaces.ticket.controller;

import com.example.common.base.Result;
import com.example.domain.ticket.service.RevenueOptimizationService;
import com.example.domain.ticket.service.StationQuotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 站点配额和收益优化控制器
 * 提供站点配额管理、动态放票、收益最大化等功能
 *
 * @author lifei
 * @date 2026/3/17
 */
@Tag(name = "站点配额与收益管理")
@RestController
@RequestMapping("/api/ticket/quota")
@RequiredArgsConstructor
public class QuotaManagementController {

    private final StationQuotaService stationQuotaService;
    private final RevenueOptimizationService revenueOptimizationService;

    /**
     * 初始化线路站点配额
     * 为指定线路配置各站点的车票配额
     *
     * @param routeCode 线路编码
     * @param quotas 站点配额配置列表
     * @return 操作结果
     */
    @Operation(summary = "初始化线路站点配额")
    @PostMapping("/init/{routeCode}")
    public Result<Void> initRouteQuotas(
            @PathVariable String routeCode,
            @RequestBody List<StationQuotaService.QuotaConfig> quotas) {
        stationQuotaService.initRouteQuotas(routeCode, quotas);
        return Result.success();
    }

    /**
     * 手动触发配额释放
     * 立即执行站点配额释放任务
     */
    @Operation(summary = "手动触发配额释放")
    @PostMapping("/release/trigger")
    public Result<Void> triggerReleaseTask() {
        stationQuotaService.executeReleaseTask();
        return Result.success();
    }

    /**
     * 为指定车次释放配额
     *
     * @param trainNumber 车次号
     * @param date 出发日期
     * @return 操作结果
     */
    @Operation(summary = "为指定车次释放配额")
    @PostMapping("/release/{trainNumber}")
    public Result<Void> releaseForTrain(
            @PathVariable String trainNumber,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        stationQuotaService.releaseQuotasForTrain(trainNumber, date);
        return Result.success();
    }

    /**
     * 调整站点配额
     * 动态调整某站点的车票配额数量
     *
     * @param ticketId 车票 ID
     * @param stationCode 站点编码
     * @param seatType 席别类型
     * @param quota 配额数量
     * @return 是否调整成功
     */
    @Operation(summary = "调整站点配额")
    @PutMapping("/adjust/{ticketId}")
    public Result<Boolean> adjustQuota(
            @PathVariable Long ticketId,
            @RequestParam String stationCode,
            @RequestParam String seatType,
            @RequestParam Integer quota) {
        boolean success = stationQuotaService.adjustStationQuota(
                ticketId, stationCode, seatType, quota);
        return Result.success(success);
    }

    /**
     * 查询站点配额使用情况
     *
     * @param trainNumber 车次号
     * @param date 出发日期
     * @param stationCode 站点编码
     * @return 配额使用信息
     */
    @Operation(summary = "查询站点配额使用")
    @GetMapping("/usage")
    public Result<StationQuotaService.QuotaUsage> getQuotaUsage(
            @RequestParam String trainNumber,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam String stationCode) {
        StationQuotaService.QuotaUsage usage = stationQuotaService.getQuotaUsage(
                trainNumber, date, stationCode);
        return Result.success(usage);
    }

    /**
     * 手动触发收益优化
     * 立即执行收益最大化优化任务
     */
    @Operation(summary = "手动触发收益优化")
    @PostMapping("/optimize/trigger")
    public Result<Void> triggerOptimizationTask() {
        revenueOptimizationService.executeOptimizationTask();
        return Result.success();
    }

    /**
     * 为指定车次执行收益优化
     *
     * @param trainNumber 车次号
     * @param date 出发日期
     * @return 操作结果
     */
    @Operation(summary = "为指定车次优化收益")
    @PostMapping("/optimize/{trainNumber}")
    public Result<Void> optimizeTrain(
            @PathVariable String trainNumber,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        revenueOptimizationService.optimizeTrainRevenue(trainNumber, date);
        return Result.success();
    }

    /**
     * 重新分配未卖出车票
     * 将滞销区间的座位调配到热销区间
     *
     * @param trainNumber 车次号
     * @param date 出发日期
     * @return 调整的座位数量
     */
    @Operation(summary = "重新分配未卖出车票")
    @PostMapping("/redistribute")
    public Result<Integer> redistributeUnsold(
            @RequestParam String trainNumber,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        int count = revenueOptimizationService.redistributeUnsoldTickets(
                trainNumber, date);
        return Result.success(count);
    }

    /**
     * 处理后补订单
     * 为所有后补订单尝试配票
     *
     * @param trainNumber 车次号
     * @param date 出发日期
     * @return 成功配票的订单数量
     */
    @Operation(summary = "处理后补订单")
    @PostMapping("/waiting-orders")
    public Result<Integer> processWaitingOrders(
            @RequestParam String trainNumber,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        int count = revenueOptimizationService.processWaitingOrders(
                trainNumber, date);
        return Result.success(count);
    }

    /**
     * 执行超售策略
     * 根据历史数据适当超售以提高上座率
     *
     * @param trainNumber 车次号
     * @param date 出发日期
     * @param seatType 席别类型
     * @return 超售的座位数
     */
    @Operation(summary = "执行超售策略")
    @PostMapping("/overdraft")
    public Result<Integer> executeOverdraft(
            @RequestParam String trainNumber,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam String seatType) {
        int count = revenueOptimizationService.executeOverdraftStrategy(
                trainNumber, date, seatType);
        return Result.success(count);
    }

    /**
     * 查询收益优化报告
     * TODO: 待实现完整的报告数据查询
     *
     * @param trainNumber 车次号
     * @param date 出发日期
     * @return 优化报告信息
     */
    @Operation(summary = "查询收益优化报告")
    @GetMapping("/report")
    public Result<RevenueOptimizationService.OptimizationReport> getOptimizationReport(
            @RequestParam String trainNumber,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        RevenueOptimizationService.OptimizationReport report = 
                revenueOptimizationService.getOptimizationReport(trainNumber, date);
        return Result.success(report);
    }

    /**
     * 初始化基础车票数据
     * 为所有线路生成未来 30 天的车票数据
     *
     * @return 操作结果
     */
    @Operation(summary = "初始化基础车票数据")
    @PostMapping("/init/base")
    public Result<Void> initBaseTickets() {
        stationQuotaService.initBaseTickets();
        return Result.success();
    }

    /**
     * 初始化指定日期的车票
     *
     * @param date 出发日期
     * @return 操作结果
     */
    @Operation(summary = "初始化指定日期车票")
    @PostMapping("/init/date")
    public Result<Void> initTicketsByDate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        stationQuotaService.initTicketsByDate(date);
        return Result.success();
    }

    /**
     * 批量初始化多天的车票
     *
     * @param startDate 开始日期
     * @param days 天数
     * @return 操作结果
     */
    @Operation(summary = "批量初始化车票")
    @PostMapping("/init/batch")
    public Result<Void> batchInitTickets(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam Integer days) {
        stationQuotaService.batchInitTickets(startDate, days);
        return Result.success();
    }

    /**
     * 检查并初始化某车次的车票
     *
     * @param trainNumber 车次号
     * @param date 出发日期
     * @return 操作结果
     */
    @Operation(summary = "初始化车次车票")
    @PostMapping("/init/{trainNumber}")
    public Result<Void> checkAndInitTrainTickets(
            @PathVariable String trainNumber,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        stationQuotaService.checkAndInitTrainTickets(trainNumber, date);
        return Result.success();
    }
}
