package com.example.domain.ticket.repository;

import com.example.domain.ticket.entity.TrainTicket;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * @author lifei
 * @date 2026/3/16
 */
public interface TrainTicketRepository {

    /**
     * 根据id查询车票
     *
     * @param id
     * @return
     */
    Optional<TrainTicket> findById(Long id);

    /**
     * 根据路线和日期查询车票
     *
     * @param fromStation
     * @param toStation
     * @param date
     * @return
     */
    List<TrainTicket> findByRouteAndDate(String fromStation, String toStation, LocalDate date);

    /**
     * 根据车次查询车票
     *
     * @param trainNumber
     * @return
     */
    List<TrainTicket> findByTrainNumber(String trainNumber);

    /**
     * 根据出发日期查询所有车票
     *
     * @param date 出发日期
     * @return 车票列表
     */
    List<TrainTicket> findByDepartDate(LocalDate date);

    /**
     * 保存车票
     *
     * @param ticket
     * @return
     */
    TrainTicket save(TrainTicket ticket);

    /**
     * 减少座位数
     *
     * @param id
     * @param seatType
     * @param count
     * @return
     */
    boolean decreaseSeat(Long id, String seatType, Integer count);

    /**
     * 增加座位数
     *
     * @param id
     * @param seatType
     * @param count
     * @return
     */
    boolean increaseSeat(Long id, String seatType, Integer count);

    /**
     * 获取可用座位数
     *
     * @param id
     * @param seatType
     * @return
     */
    Integer getAvailableSeats(Long id, String seatType);
}