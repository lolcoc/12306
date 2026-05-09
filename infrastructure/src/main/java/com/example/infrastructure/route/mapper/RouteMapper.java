package com.example.infrastructure.route.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.infrastructure.route.po.RoutePO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Mapper
public interface RouteMapper extends BaseMapper<RoutePO> {
}
