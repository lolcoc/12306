package com.example.domain.order.repository;

import com.example.domain.order.entity.Order;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 订单数据访问接口
 * <p>
 * 定义了订单数据的持久化操作，由基础设施层实现
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
public interface OrderRepository {
    /**
     * 根据 ID 查询订单
     *
     * @param id 订单 ID
     * @return 订单对象（可能为空）
     */
    Optional<Order> findById(Long id);

    /**
     * 根据订单号查询订单
     *
     * @param orderNo 订单号
     * @return 订单对象（可能为空）
     */
    Optional<Order> findByOrderNo(String orderNo);

    /**
     * 根据用户 ID 查询订单列表
     *
     * @param userId 用户 ID
     * @return 订单列表
     */
    List<Order> findByUserId(Long userId);

    /**
     * 保存订单
     *
     * @param order 订单对象
     * @return 保存后的订单对象
     */
    Order save(Order order);

    /**
     * 更新订单状态
     *
     * @param id 订单 ID
     * @param status 新状态
     * @return 是否更新成功
     */
    boolean updateStatus(Long id, Integer status);

    /**
     * 根据车次和日期查询订单列表
     *
     * @param trainNumber 车次
     * @param departDate 出发日期
     * @return 订单列表
     */
    List<Order> findByTrainNumberAndDate(String trainNumber, LocalDate departDate);
}
