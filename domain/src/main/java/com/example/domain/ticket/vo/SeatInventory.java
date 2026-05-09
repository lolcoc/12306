package com.example.domain.ticket.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 座位库存视图对象
 * <p>
 * 表示某一席别的座位库存信息
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatInventory {
    /**
     * 座位类型
     */
    private String seatType;
    /**
     * 总座位数
     */
    private Integer total;
    /**
     * 剩余座位数
     */
    private Integer available;
    /**
     * 票价
     */
    private BigDecimal price;
}
