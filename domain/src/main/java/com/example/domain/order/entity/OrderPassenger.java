package com.example.domain.order.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 订单乘客实体类
 * <p>
 * 表示订单中的乘客信息
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPassenger {
    /**
     * 乘客 ID
     */
    private Long passengerId;
    /**
     * 乘客姓名
     */
    private String passengerName;
    /**
     * 证件类型
     */
    private String idType;
    /**
     * 证件号码
     */
    private String idNumber;
    /**
     * 座位号
     */
    private String seatNo;
    /**
     * 票价
     */
    private BigDecimal price;
}
