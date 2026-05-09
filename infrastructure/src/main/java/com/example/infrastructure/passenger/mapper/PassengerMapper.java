package com.example.infrastructure.passenger.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.infrastructure.passenger.po.PassengerPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Mapper
public interface PassengerMapper extends BaseMapper<PassengerPO> {
}
