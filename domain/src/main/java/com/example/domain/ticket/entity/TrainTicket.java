package com.example.domain.ticket.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 火车票实体类
 * <p>
 * 表示某一车次在特定日期的车票信息，包含座位库存和价格
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainTicket {
    /**
     * 车票 ID
     */
    private Long id;
    /**
     * 车次号
     */
    private String trainNumber;
    /**
     * 出发站
     */
    private String fromStation;
    /**
     * 到达站
     */
    private String toStation;
    /**
     * 发车日期
     */
    private LocalDate departDate;
    /**
     * 发车时间
     */
    private LocalDateTime departTime;
    /**
     * 到达时间
     */
    private LocalDateTime arriveTime;
    /**
     * 座位类型
     */
    private String seatType;
    /**
     * 票价
     */
    private BigDecimal price;
    /**
     * 总座位数
     */
    private Integer totalSeats;
    /**
     * 剩余座位数
     */
    private Integer availableSeats;
    /**
     * 车票状态：0-停售，1-销售中，2-已售罄
     */
    private Integer status;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
