package com.example.infrastructure.auth.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.util.BeanConvertUtil;
import com.example.domain.auth.entity.User;
import com.example.domain.auth.repository.UserRepository;
import com.example.infrastructure.auth.mapper.UserMapper;
import com.example.infrastructure.auth.po.UserPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author lifei
 * @date 2026/3/16
 */
@Component
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;

    @Override
    public Optional<User> findByUsername(String username) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getUsername, username);
        UserPO userPO = userMapper.selectOne(wrapper);
        return Optional.ofNullable(BeanConvertUtil.convert(userPO, User.class));
    }

    @Override
    public Optional<User> findById(Long id) {
        UserPO userPO = userMapper.selectById(id);
        return Optional.ofNullable(BeanConvertUtil.convert(userPO, User.class));
    }

    @Override
    public Optional<User> findByPhone(String phone) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getPhone, phone);
        UserPO userPO = userMapper.selectOne(wrapper);
        return Optional.ofNullable(BeanConvertUtil.convert(userPO, User.class));
    }

    @Override
    public User save(User user) {
        UserPO userPO = BeanConvertUtil.convert(user, UserPO.class);
        if (user.getId() == null) {
            userMapper.insert(userPO);
        } else {
            userMapper.updateById(userPO);
        }
        return BeanConvertUtil.convert(userPO, User.class);
    }

    @Override
    public boolean existsByUsername(String username) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getUsername, username);
        return userMapper.selectCount(wrapper) > 0;
    }

    @Override
    public boolean existsByPhone(String phone) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getPhone, phone);
        return userMapper.selectCount(wrapper) > 0;
    }
}