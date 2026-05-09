package com.example.domain.auth.constant;

/**
 * 认证模块常量类
 *
 * @author lifei
 * @date 2026/4/13
 */
public class AuthConstants {

    private AuthConstants() {
        throw new IllegalStateException("常量类不允许实例化");
    }

    // ========== Token 配置 ==========

    /** Token 前缀 */
    public static final String TOKEN_PREFIX = "auth:token:";

    /** Token 有效期（小时） */
    public static final long TOKEN_EXPIRE_HOURS = 24;

    /** Token 有效期（秒） */
    public static final long TOKEN_EXPIRE_SECONDS = TOKEN_EXPIRE_HOURS * 3600;

    // ========== 用户状态 ==========

    /** 用户正常状态 */
    public static final int USER_STATUS_NORMAL = 1;

    /** 用户禁用状态 */
    public static final int USER_STATUS_DISABLED = 0;

    // ========== 密码加密 ==========

    /** BCrypt 加密强度 */
    public static final int BCRYPT_STRENGTH = 10;
}
