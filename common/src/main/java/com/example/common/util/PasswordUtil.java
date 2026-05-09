package com.example.common.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密工具类
 * <p>
 * 使用 BCrypt 算法进行密码加密和验证，比 MD5 更安全：
 * - 自动加盐，防止彩虹表攻击
 * - 可调节加密强度
 * - 每次加密结果不同，但验证一致
 * </p>
 *
 * @author lifei
 * @date 2026/4/13
 */
public class PasswordUtil {

    private static final PasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    /**
     * 加密密码
     *
     * @param rawPassword 明文密码
     * @return BCrypt 加密后的密文
     */
    public static String encode(String rawPassword) {
        return PASSWORD_ENCODER.encode(rawPassword);
    }

    /**
     * 验证密码
     *
     * @param rawPassword 明文密码
     * @param encodedPassword BCrypt 加密后的密文
     * @return true-密码匹配；false-密码不匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return PASSWORD_ENCODER.matches(rawPassword, encodedPassword);
    }

    /**
     * 判断是否需要重新加密（用于密码迁移）
     *
     * @param encodedPassword 加密后的密码
     * @return true-需要重新加密（MD5 格式）；false-已是 BCrypt 格式
     */
    public static boolean needsRehash(String encodedPassword) {
        // BCrypt 密码以 $2a$、$2b$ 或 $2y$ 开头
        return encodedPassword != null && !encodedPassword.startsWith("$2");
    }
}
