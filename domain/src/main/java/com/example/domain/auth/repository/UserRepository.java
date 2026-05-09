package com.example.domain.auth.repository;

import com.example.domain.auth.entity.User;

import java.util.Optional;

/**
 * 用户数据访问接口
 * <p>
 * 定义了用户数据的持久化操作，由基础设施层实现
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
public interface UserRepository {
    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户对象（可能为空）
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据 ID 查询用户
     *
     * @param id 用户 ID
     * @return 用户对象（可能为空）
     */
    Optional<User> findById(Long id);

    /**
     * 根据手机号查询用户
     *
     * @param phone 手机号
     * @return 用户对象（可能为空）
     */
    Optional<User> findByPhone(String phone);

    /**
     * 保存用户
     *
     * @param user 用户对象
     * @return 保存后的用户对象
     */
    User save(User user);

    /**
     * 判断用户名是否存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 判断手机号是否存在
     *
     * @param phone 手机号
     * @return 是否存在
     */
    boolean existsByPhone(String phone);
}
