package com.example.infrastructure.order.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.util.BeanConvertUtil;
import com.example.domain.order.entity.Order;
import com.example.domain.order.repository.OrderRepository;
import com.example.infrastructure.order.mapper.OrderMapper;
import com.example.infrastructure.order.po.OrderPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Component
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderMapper orderMapper;

    @Override
    public Optional<Order> findById(Long id) {
        OrderPO orderPO = orderMapper.selectById(id);
        return Optional.ofNullable(BeanConvertUtil.convert(orderPO, Order.class));
    }

    @Override
    public Optional<Order> findByOrderNo(String orderNo) {
        LambdaQueryWrapper<OrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderPO::getOrderNo, orderNo);
        OrderPO orderPO = orderMapper.selectOne(wrapper);
        return Optional.ofNullable(BeanConvertUtil.convert(orderPO, Order.class));
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        LambdaQueryWrapper<OrderPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderPO::getUserId, userId)
                .orderByDesc(OrderPO::getCreateTime);
        List<OrderPO> orderPOs = orderMapper.selectList(wrapper);
        return BeanConvertUtil.convertList(orderPOs, Order.class);
    }

    @Override
    public Order save(Order order) {
        OrderPO orderPO = BeanConvertUtil.convert(order, OrderPO.class);
        if (order.getId() == null) {
            orderMapper.insert(orderPO);
        } else {
            orderMapper.updateById(orderPO);
        }
        return BeanConvertUtil.convert(orderPO, Order.class);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        OrderPO orderPO = orderMapper.selectById(id);
        if (orderPO != null) {
            orderPO.setStatus(status);
            orderMapper.updateById(orderPO);
            return true;
        }
        return false;
    }

    @Override
    public List<Order> findByTrainNumberAndDate(String trainNumber, LocalDate departDate) {
        if (trainNumber == null || departDate == null) {
            return List.of();
        }

        LambdaQueryWrapper<OrderPO> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(OrderPO::getTrainNumber, trainNumber)
                .ge(OrderPO::getDepartTime, departDate.atStartOfDay())
                .lt(OrderPO::getDepartTime, departDate.plusDays(1).atStartOfDay())
                .orderByAsc(OrderPO::getCreateTime);

        List<OrderPO> orderPOs = orderMapper.selectList(wrapper);
        if (orderPOs == null) {
            return List.of();
        }
        return BeanConvertUtil.convertList(orderPOs, Order.class);
    }
}