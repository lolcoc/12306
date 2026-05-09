package com.example.infrastructure.auth.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.infrastructure.auth.po.UserPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author lifei
 * @date 2026/3/16
 */
@Mapper
public interface UserMapper extends BaseMapper<UserPO> {
}
