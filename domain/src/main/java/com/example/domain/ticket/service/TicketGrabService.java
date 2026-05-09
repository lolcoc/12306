package com.example.domain.ticket.service;

import com.example.domain.order.entity.Order;
import com.example.domain.ticket.vo.GrabTicketRequest;

/**
 * 抢票服务接口
 * <p>
 * 提供车票抢购、取消等功能
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
public interface TicketGrabService {

    /**
     * 抢票
     *
     * @param request 抢票请求
     * @param userId  用户 ID
     * @return 订单信息
     */
    Order grabTicket(GrabTicketRequest request, String userId);

    /**
     * 取消抢票
     *
     * @param orderId 订单 ID
     */
    void cancelGrab(String orderId);

    /**
     * 检查库存是否充足
     *
     * @param trainNumber 列车编号
     * @param fromStation 起点站
     * @param toStation   终点站
     * @param seatType    座位类型
     * @param count       座位数量
     * @return true-有库存，false-无库存
     */
    boolean checkInventory(String trainNumber, String fromStation, String toStation,
                           String seatType, Integer count);
}
