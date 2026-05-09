package com.example.domain.ticket.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 车票收益优化服务
 * 负责在发车前进行座位动态调整和后补订单处理
 *
 * @author lifei
 * @date 2026/3/17
 */
public interface RevenueOptimizationService {

    /**
     * 执行收益优化任务
     * 对即将发车的车次进行座位调整和超售处理
     */
    void executeOptimizationTask();

    /**
     * 为指定车次执行收益优化
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     */
    void optimizeTrainRevenue(String trainNumber, LocalDate departDate);

    /**
     * 调整未卖出车票的配额分配
     * 将滞销区间的座位调配到热销区间
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 调整的座位数量
     */
    int redistributeUnsoldTickets(String trainNumber, LocalDate departDate);

    /**
     * 处理后补订单
     * 为所有后补订单尝试配票
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 成功配票的订单数量
     */
    int processWaitingOrders(String trainNumber, LocalDate departDate);

    /**
     * 执行超售策略
     * 根据历史数据和当前销售情况，适当超售
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @param seatType 席别类型
     * @return 超售的座位数
     */
    int executeOverdraftStrategy(String trainNumber, LocalDate departDate, String seatType);

    /**
     * 查询收益优化报告
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 优化报告信息
     */
    OptimizationReport getOptimizationReport(String trainNumber, LocalDate departDate);

    /**
     * 后补订单信息
     */
    class WaitingOrder {
        private Long orderId;
        private String orderNo;
        private Long userId;
        private String fromStation;
        private String toStation;
        private String seatType;
        private Integer passengerCount;
        private java.time.LocalDateTime createTime;
        private Integer status; // 0-待处理，1-配票成功，2-配票失败

        public WaitingOrder() {
        }

        // Getters and Setters
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        public String getOrderNo() { return orderNo; }
        public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getFromStation() { return fromStation; }
        public void setFromStation(String fromStation) { this.fromStation = fromStation; }
        public String getToStation() { return toStation; }
        public void setToStation(String toStation) { this.toStation = toStation; }
        public String getSeatType() { return seatType; }
        public void setSeatType(String seatType) { this.seatType = seatType; }
        public Integer getPassengerCount() { return passengerCount; }
        public void setPassengerCount(Integer passengerCount) { this.passengerCount = passengerCount; }
        public java.time.LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(java.time.LocalDateTime createTime) { this.createTime = createTime; }
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
    }

    /**
     * 优化报告信息
     */
    class OptimizationReport {
        private String trainNumber;
        private LocalDate departDate;
        private Integer totalSeats;
        private Integer soldSeats;
        private Integer availableSeats;
        private Double sellThroughRate;
        private Integer waitingOrders;
        private Integer successfulAllocations;
        private Integer redistributedSeats;
        private Integer overdraftSeats;
        private BigDecimal estimatedRevenue;
        private java.time.LocalDateTime lastOptimizeTime;

        // Getters and Setters
        public String getTrainNumber() { return trainNumber; }
        public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }
        public LocalDate getDepartDate() { return departDate; }
        public void setDepartDate(LocalDate departDate) { this.departDate = departDate; }
        public Integer getTotalSeats() { return totalSeats; }
        public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }
        public Integer getSoldSeats() { return soldSeats; }
        public void setSoldSeats(Integer soldSeats) { this.soldSeats = soldSeats; }
        public Integer getAvailableSeats() { return availableSeats; }
        public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }
        public Double getSellThroughRate() { return sellThroughRate; }
        public void setSellThroughRate(Double sellThroughRate) { this.sellThroughRate = sellThroughRate; }
        public Integer getWaitingOrders() { return waitingOrders; }
        public void setWaitingOrders(Integer waitingOrders) { this.waitingOrders = waitingOrders; }
        public Integer getSuccessfulAllocations() { return successfulAllocations; }
        public void setSuccessfulAllocations(Integer successfulAllocations) { this.successfulAllocations = successfulAllocations; }
        public Integer getRedistributedSeats() { return redistributedSeats; }
        public void setRedistributedSeats(Integer redistributedSeats) { this.redistributedSeats = redistributedSeats; }
        public Integer getOverdraftSeats() { return overdraftSeats; }
        public void setOverdraftSeats(Integer overdraftSeats) { this.overdraftSeats = overdraftSeats; }
        public BigDecimal getEstimatedRevenue() { return estimatedRevenue; }
        public void setEstimatedRevenue(BigDecimal estimatedRevenue) { this.estimatedRevenue = estimatedRevenue; }
        public java.time.LocalDateTime getLastOptimizeTime() { return lastOptimizeTime; }
        public void setLastOptimizeTime(java.time.LocalDateTime lastOptimizeTime) { this.lastOptimizeTime = lastOptimizeTime; }
    }
}
