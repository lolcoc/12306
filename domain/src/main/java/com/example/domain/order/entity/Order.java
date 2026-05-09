package com.example.domain.order.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单实体类
 * <p>
 * 表示用户购买车票的订单信息
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    /**
     * 订单 ID
     */
    private Long id;
    /**
     * 订单号（唯一标识）
     */
    private String orderNo;
    /**
     * 用户 ID
     */
    private Long userId;
    /**
     * 车票 ID
     */
    private Long ticketId;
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
     * 发车时间
     */
    private LocalDateTime departTime;
    /**
     * 座位类型
     */
    private String seatType;
    /**
     * 订单总价
     */
    private BigDecimal totalPrice;
    /**
     * 订单状态：0-待支付，1-已支付，2-已取消，3-已完成
     */
    private Integer status;
    /**
     * 乘客列表
     */
    private List<OrderPassenger> passengers;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 支付时间
     */
    private LocalDateTime payTime;
    /**
     * 取消时间
     */
    private LocalDateTime cancelTime;
}
