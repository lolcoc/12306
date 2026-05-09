package com.example.infrastructure.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.infrastructure.order.po.OrderPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Mapper
public interface OrderMapper extends BaseMapper<OrderPO> {
}
