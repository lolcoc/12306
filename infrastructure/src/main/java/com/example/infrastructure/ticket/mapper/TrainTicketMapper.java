package com.example.infrastructure.ticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.infrastructure.ticket.po.TrainTicketPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Mapper
public interface TrainTicketMapper extends BaseMapper<TrainTicketPO> {
}
