package com.example.domain.ticket.service;

import java.time.LocalDate;
import java.util.List;

/**
 * 站点配额管理服务
 * 负责各站点车票配额的分配和释放
 *
 * @author lifei
 * @date 2026/3/17
 */
public interface StationQuotaService {

    /**
     * 初始化线路的站点配额
     *
     * @param routeCode 线路编码
     * @param quotas 站点配额配置
     */
    void initRouteQuotas(String routeCode, List<QuotaConfig> quotas);

    /**
     * 初始化基础车票信息
     */
    void initBaseTickets();

    /**
     * 初始化指定日期的站点配额
     *
     * @param date 日期
     */
    void initTicketsByDate(LocalDate date);

    /**
     * 批量初始化指定日期的站点配额
     *
     * @param startDate 起始日期
     * @param days 天数
     */
    void batchInitTickets(LocalDate startDate, int days);

    /**
     * 检查并初始化指定车次和日期的站点配额
     *
     * @param trainNumber 车次号
     * @param date 日期
     */
    void checkAndInitTrainTickets(String trainNumber, LocalDate date);

    /**
     * 执行定时放票任务
     * 根据配置的时间点释放各站点的车票
     */
    void executeReleaseTask();

    /**
     * 为指定车次和日期执行配额释放
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     */
    void releaseQuotasForTrain(String trainNumber, LocalDate departDate);

    /**
     * 调整某站点的配额
     *
     * @param ticketId 车票 ID
     * @param stationCode 站点编码
     * @param seatType 席别类型
     * @param newQuota 新配额数量
     * @return 是否调整成功
     */
    boolean adjustStationQuota(Long ticketId, String stationCode, String seatType, Integer newQuota);

    /**
     * 查询站点配额使用情况
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @param stationCode 站点编码
     * @return 配额使用信息
     */
    QuotaUsage getQuotaUsage(String trainNumber, LocalDate departDate, String stationCode);

    /**
     * 配额配置信息
     */
    class QuotaConfig {
        private String stationCode;
        private String stationName;
        private Integer orderIndex;
        private Integer businessQuota;
        private Integer firstClassQuota;
        private Integer secondClassQuota;
        private Integer softSleeperQuota;
        private Integer hardSleeperQuota;
        private Integer hardSeatQuota;
        private Integer releaseOffsetMinutes;
        private Boolean isKeyStation;

        // Getters and Setters
        public String getStationCode() { return stationCode; }
        public void setStationCode(String stationCode) { this.stationCode = stationCode; }
        public String getStationName() { return stationName; }
        public void setStationName(String stationName) { this.stationName = stationName; }
        public Integer getOrderIndex() { return orderIndex; }
        public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
        public Integer getBusinessQuota() { return businessQuota; }
        public void setBusinessQuota(Integer businessQuota) { this.businessQuota = businessQuota; }
        public Integer getFirstClassQuota() { return firstClassQuota; }
        public void setFirstClassQuota(Integer firstClassQuota) { this.firstClassQuota = firstClassQuota; }
        public Integer getSecondClassQuota() { return secondClassQuota; }
        public void setSecondClassQuota(Integer secondClassQuota) { this.secondClassQuota = secondClassQuota; }
        public Integer getSoftSleeperQuota() { return softSleeperQuota; }
        public void setSoftSleeperQuota(Integer softSleeperQuota) { this.softSleeperQuota = softSleeperQuota; }
        public Integer getHardSleeperQuota() { return hardSleeperQuota; }
        public void setHardSleeperQuota(Integer hardSleeperQuota) { this.hardSleeperQuota = hardSleeperQuota; }
        public Integer getHardSeatQuota() { return hardSeatQuota; }
        public void setHardSeatQuota(Integer hardSeatQuota) { this.hardSeatQuota = hardSeatQuota; }
        public Integer getReleaseOffsetMinutes() { return releaseOffsetMinutes; }
        public void setReleaseOffsetMinutes(Integer releaseOffsetMinutes) { this.releaseOffsetMinutes = releaseOffsetMinutes; }
        public Boolean getIsKeyStation() { return isKeyStation; }
        public void setIsKeyStation(Boolean isKeyStation) { this.isKeyStation = isKeyStation; }
    }

    /**
     * 配额使用信息
     */
    class QuotaUsage {
        private String trainNumber;
        private LocalDate departDate;
        private String stationCode;
        private String stationName;
        private Integer totalQuota;
        private Integer usedQuota;
        private Integer availableQuota;
        private Double usageRatio;
        private java.time.LocalDateTime releaseTime;
        private Boolean isReleased;

        // Getters and Setters
        public String getTrainNumber() { return trainNumber; }
        public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }
        public LocalDate getDepartDate() { return departDate; }
        public void setDepartDate(LocalDate departDate) { this.departDate = departDate; }
        public String getStationCode() { return stationCode; }
        public void setStationCode(String stationCode) { this.stationCode = stationCode; }
        public String getStationName() { return stationName; }
        public void setStationName(String stationName) { this.stationName = stationName; }
        public Integer getTotalQuota() { return totalQuota; }
        public void setTotalQuota(Integer totalQuota) { this.totalQuota = totalQuota; }
        public Integer getUsedQuota() { return usedQuota; }
        public void setUsedQuota(Integer usedQuota) { this.usedQuota = usedQuota; }
        public Integer getAvailableQuota() { return availableQuota; }
        public void setAvailableQuota(Integer availableQuota) { this.availableQuota = availableQuota; }
        public Double getUsageRatio() { return usageRatio; }
        public void setUsageRatio(Double usageRatio) { this.usageRatio = usageRatio; }
        public java.time.LocalDateTime getReleaseTime() { return releaseTime; }
        public void setReleaseTime(java.time.LocalDateTime releaseTime) { this.releaseTime = releaseTime; }
        public Boolean getIsReleased() { return isReleased; }
        public void setIsReleased(Boolean isReleased) { this.isReleased = isReleased; }
    }
}
