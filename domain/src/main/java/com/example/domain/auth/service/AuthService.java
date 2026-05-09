package com.example.domain.auth.service;

import com.example.domain.auth.entity.User;
import com.example.domain.auth.vo.TokenVO;

/**
 * 认证服务接口
 * <p>
 * 提供用户登录、注册、登出等认证功能
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
public interface AuthService {
    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return Token 信息（包含访问令牌和刷新令牌）
     */
    TokenVO login(String username, String password);

    /**
     * 用户注册
     *
     * @param user 用户信息
     * @return 注册后的用户信息
     */
    User register(User user);

    /**
     * 用户登出
     *
     * @param token 访问令牌
     */
    void logout(String token);

    /**
     * 获取当前登录用户信息
     *
     * @param token 访问令牌
     * @return 用户信息
     */
    User getCurrentUser(String token);

    /**
     * 验证 Token 是否有效
     *
     * @param token 访问令牌
     * @return true-有效，false-无效
     */
    boolean validateToken(String token);
}
