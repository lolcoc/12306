package com.example.application.auth.service;

import cn.hutool.crypto.SecureUtil;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.BusinessException;
import com.example.common.util.PasswordUtil;
import com.example.domain.auth.constant.AuthConstants;
import com.example.domain.auth.entity.User;
import com.example.domain.auth.repository.UserRepository;
import com.example.domain.auth.service.AuthService;
import com.example.domain.auth.vo.TokenVO;
import com.example.infrastructure.config.BusinessMetrics;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 * <p>实现用户登录、注册、登出、获取当前登录用户信息、验证令牌有效性等功能</p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StringRedisTemplate redisTemplate;
    private final BusinessMetrics businessMetrics;

    private static final String TOKEN_PREFIX = AuthConstants.TOKEN_PREFIX;

    /** Token 有效期（小时） */
    private static final long TOKEN_EXPIRE_HOURS = 24;

    /** 用户正常状态标识 */
    private static final int USER_STATUS_NORMAL = 1;

    /**
     * 用户登录
     * <p>验证用户名密码，生成并返回访问令牌</p>
     *
     * @param username 用户名
     * @param password 密码（明文）
     * @return 包含访问令牌、刷新令牌和过期时间的 VO 对象
     * @throws BusinessException 当用户名或密码为空、用户不存在、密码错误或用户被禁用时抛出
     */
    @Override
    public TokenVO login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException("用户名和密码不能为空");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXIST.getCode(),
                        ErrorCode.USER_NOT_EXIST.getMessage()));

        boolean passwordMatches;

        if (PasswordUtil.needsRehash(user.getPassword())) {
            cn.hutool.crypto.SecureUtil.md5(password);
            String md5Password = cn.hutool.crypto.SecureUtil.md5(password);
            passwordMatches = md5Password.equals(user.getPassword());

            if (passwordMatches) {
                String newPassword = PasswordUtil.encode(password);
                user.setPassword(newPassword);
                userRepository.save(user);
            }
        } else {
            passwordMatches = PasswordUtil.matches(password, user.getPassword());
        }

        if (!passwordMatches) {
            businessMetrics.recordLogin(false);
            throw new BusinessException(ErrorCode.PASSWORD_ERROR.getCode(),
                    ErrorCode.PASSWORD_ERROR.getMessage());
        }

        if (user.getStatus() != AuthConstants.USER_STATUS_NORMAL) {
            businessMetrics.recordLogin(false);
            throw new BusinessException("用户已被禁用");
        }

        businessMetrics.recordLogin(true);
        return generateToken(user.getId());
    }

    /**
     * 用户注册
     * <p>创建新用户并保存到数据库</p>
     *
     * @param user 用户信息（包含用户名、密码、手机号）
     * @return 保存后的用户实体
     * @throws BusinessException 当用户名或密码为空、手机号为空、用户名已存在或手机号已注册时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(User user) {
        if (!StringUtils.hasText(user.getUsername()) || !StringUtils.hasText(user.getPassword())) {
            throw new BusinessException("用户名和密码不能为空");
        }

        if (!StringUtils.hasText(user.getPhone())) {
            throw new BusinessException("手机号不能为空");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        if (userRepository.existsByPhone(user.getPhone())) {
            throw new BusinessException("手机号已注册");
        }

        user.setPassword(PasswordUtil.encode(user.getPassword()));
        user.setStatus(USER_STATUS_NORMAL);
        return userRepository.save(user);
    }

    /**
     * 用户登出
     * <p>删除 Redis 中的令牌记录</p>
     *
     * @param token 访问令牌
     */
    @Override
    public void logout(String token) {
        String key = TOKEN_PREFIX + token;
        redisTemplate.delete(key);
    }

    /**
     * 获取当前登录用户信息
     * <p>根据令牌从 Redis 中获取用户 ID，再查询用户详情</p>
     *
     * @param token 访问令牌
     * @return 用户实体信息
     * @throws BusinessException 当令牌无效、令牌数据格式错误或用户不存在时抛出
     */
    @Override
    public User getCurrentUser(String token) {
        String key = TOKEN_PREFIX + token;
        String userIdStr = redisTemplate.opsForValue().get(key);
        if (userIdStr == null) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID.getCode(),
                    ErrorCode.TOKEN_INVALID.getMessage());
        }

        Long userId;
        try {
            userId = Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            throw new BusinessException("Token 数据格式错误");
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXIST.getCode(),
                        ErrorCode.USER_NOT_EXIST.getMessage()));
    }

    /**
     * 验证令牌是否有效
     * <p>检查 Redis 中是否存在该令牌</p>
     *
     * @param token 访问令牌
     * @return true-令牌有效；false-令牌无效
     */
    @Override
    public boolean validateToken(String token) {
        String key = TOKEN_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * 生成访问令牌和刷新令牌
     * <p>使用 UUID 生成唯一令牌，存储到 Redis 并设置过期时间</p>
     *
     * @param userId 用户 ID
     * @return 包含访问令牌、刷新令牌和过期信息的 VO 对象
     */
    private TokenVO generateToken(Long userId) {
        String accessToken = UUID.randomUUID().toString().replace("-", "");
        String refreshToken = UUID.randomUUID().toString().replace("-", "");
        String key = TOKEN_PREFIX + accessToken;
        redisTemplate.opsForValue().set(key, userId.toString(),
                AuthConstants.TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        return TokenVO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(AuthConstants.TOKEN_EXPIRE_SECONDS)
                .expireTime(LocalDateTime.now().plusHours(AuthConstants.TOKEN_EXPIRE_HOURS))
                .build();
    }
}