package com.example.infrastructure.passenger.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Data
@TableName("t_passenger")
public class PassengerPO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long userId;
    private String passengerName;
    private String idType;
    private String idNumber;
    private String phone;
    private Integer passengerType;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}