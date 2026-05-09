package com.example.domain.auth.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * <p>
 * 表示系统的注册用户，包含用户的基本信息和认证信息
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    /**
     * 用户 ID
     */
    private Long id;
    /**
     * 用户名（登录账号）
     */
    private String username;
    /**
     * 密码（加密存储）
     */
    private String password;
    /**
     * 真实姓名
     */
    private String realName;
    /**
     * 身份证号
     */
    private String idNumber;
    /**
     * 手机号码
     */
    private String phone;
    /**
     * 邮箱地址
     */
    private String email;
    /**
     * 用户状态：0-禁用，1-正常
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
