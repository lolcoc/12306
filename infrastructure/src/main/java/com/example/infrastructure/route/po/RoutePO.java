package com.example.infrastructure.route.po;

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
@TableName("t_route")
public class RoutePO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String routeCode;
    private String routeName;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
