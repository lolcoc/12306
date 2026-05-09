package com.example.domain.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Token 视图对象
 * <p>
 * 用于封装登录成功后返回的 Token 信息
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenVO {
    /**
     * 访问令牌
     */
    private String accessToken;
    /**
     * 刷新令牌
     */
    private String refreshToken;
    /**
     * 过期时间（秒）
     */
    private Long expiresIn;
    /**
     * 过期时间（具体时间戳）
     */
    private LocalDateTime expireTime;
}
