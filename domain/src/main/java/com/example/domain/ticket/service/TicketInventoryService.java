package com.example.domain.ticket.service;

/**
 * 票务库存管理服务
 * 负责车票的动态放票和库存调整
 *
 * @author lifei
 * @date 2026/3/17
 */
public interface TicketInventoryService {

    /**
     * 执行定时放票任务
     * 根据配置的放票策略，在发车前不同时间点释放车票
     */
    void executeReleaseTask();

    /**
     * 为指定车次执行放票
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     */
    void releaseTicketsForTrain(String trainNumber, java.time.LocalDate departDate);

    /**
     * 调整某区间的座位分配
     *
     * @param ticketId 车票 ID
     * @param newTotalSeats 新的总座位数
     * @return 是否调整成功
     */
    boolean adjustSeatAllocation(Long ticketId, Integer newTotalSeats);

    /**
     * 查询当前放票策略状态
     *
     * @param trainNumber 车次号
     * @param departDate 出发日期
     * @return 放票进度信息
     */
    ReleaseProgress getReleaseProgress(String trainNumber, java.time.LocalDate departDate);

    /**
     * 放票进度信息
     */
    class ReleaseProgress {
        private String trainNumber;
        private java.time.LocalDate departDate;
        private Integer currentStage;
        private Double releasedRatio;
        private Integer totalSeats;
        private Integer availableSeats;
        private java.time.LocalDateTime nextReleaseTime;

        // Getters and Setters
        public String getTrainNumber() { return trainNumber; }
        public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }
        public java.time.LocalDate getDepartDate() { return departDate; }
        public void setDepartDate(java.time.LocalDate departDate) { this.departDate = departDate; }
        public Integer getCurrentStage() { return currentStage; }
        public void setCurrentStage(Integer currentStage) { this.currentStage = currentStage; }
        public Double getReleasedRatio() { return releasedRatio; }
        public void setReleasedRatio(Double releasedRatio) { this.releasedRatio = releasedRatio; }
        public Integer getTotalSeats() { return totalSeats; }
        public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }
        public Integer getAvailableSeats() { return availableSeats; }
        public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }
        public java.time.LocalDateTime getNextReleaseTime() { return nextReleaseTime; }
        public void setNextReleaseTime(java.time.LocalDateTime nextReleaseTime) { this.nextReleaseTime = nextReleaseTime; }
    }
}
