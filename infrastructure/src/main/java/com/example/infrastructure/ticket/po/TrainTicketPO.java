package com.example.infrastructure.ticket.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Data
@TableName("t_train_ticket")
public class TrainTicketPO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String trainNumber;
    private String fromStation;
    private String toStation;
    private LocalDate departDate;
    private LocalDateTime departTime;
    private LocalDateTime arriveTime;
    private String seatType;
    private BigDecimal price;
    private Integer totalSeats;
    private Integer availableSeats;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
