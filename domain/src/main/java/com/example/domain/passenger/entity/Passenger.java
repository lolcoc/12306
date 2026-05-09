package com.example.domain.passenger.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 乘客实体类
 * <p>
 * 表示用户的常用联系人信息
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Passenger {
    /**
     * 乘客 ID
     */
    private Long id;
    /**
     * 用户 ID（所属用户）
     */
    private Long userId;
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
     * 手机号码
     */
    private String phone;
    /**
     * 乘客类型：0-成人，1-儿童，2-学生等
     */
    private Integer passengerType;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}