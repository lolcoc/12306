package com.example.domain.ticket.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * 抢票请求视图对象
 * <p>
 * 封装用户抢票时提交的请求参数
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GrabTicketRequest {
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
     * 座位类型
     */
    private String seatType;
    /**
     * 乘客 ID 列表
     */
    private List<Long> passengerIds;
    /**
     * 座位需求（如连座、靠窗等）
     */
    private String seatRequirement;
}
