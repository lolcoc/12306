package com.example.infrastructure.route.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Data
@TableName("t_train_info")
public class TrainInfoPO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String trainNumber;
    private Long routeId;
    private String trainType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String runDays;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

