package com.example.infrastructure.task;

import com.example.domain.ticket.service.RevenueOptimizationService;
import com.example.domain.ticket.service.StationQuotaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 站点配额和收益优化定时任务
 *
 * @author lifei
 * @date 2026/3/17
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QuotaReleaseScheduler {

    private final StationQuotaService stationQuotaService;
    private final RevenueOptimizationService revenueOptimizationService;

    /**
     * 每小时执行一次配额释放任务
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void hourlyQuotaReleaseTask() {
        log.info("开始执行小时配额释放任务...");
        stationQuotaService.executeReleaseTask();
    }

    /**
     * 每 6 小时执行一次收益优化任务
     */
    @Scheduled(cron = "0 0 */6 * * ?")
    public void revenueOptimizationTask() {
        log.info("开始执行收益优化任务...");
        revenueOptimizationService.executeOptimizationTask();
    }

    /**
     * 每天凌晨 1 点执行全程票释放
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void dailyFullRouteReleaseTask() {
        log.info("开始执行每日全程票释放任务...");
        stationQuotaService.executeReleaseTask();
    }

    /**
     * 每天早上 6 点执行后补订单处理
     */
    @Scheduled(cron = "0 0 6 * * ?")
    public void morningWaitingOrderTask() {
        log.info("开始后补订单处理...");
        revenueOptimizationService.processWaitingOrders(null, null);
    }

    /**
     * 每天凌晨 2 点初始化未来 30 天的基础车票数据
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyBaseTicketInitTask() {
        log.info("开始初始化基础车票数据...");
        stationQuotaService.initBaseTickets();
    }

    /**
     * 每天凌晨 3 点批量初始化未来 7 天的车票
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void weeklyBatchInitTask() {
        log.info("开始批量初始化未来 7 天车票...");
        stationQuotaService.batchInitTickets(LocalDate.now(), 7);
    }
}
