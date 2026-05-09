package com.example.infrastructure.ticket.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.util.BeanConvertUtil;
import com.example.domain.ticket.entity.TrainTicket;
import com.example.domain.ticket.repository.TrainTicketRepository;
import com.example.infrastructure.ticket.mapper.TrainTicketMapper;
import com.example.infrastructure.ticket.po.TrainTicketPO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * @author lifei
 * @date 2026/3/16
 */
@Component
@RequiredArgsConstructor
public class TrainTicketRepositoryImpl implements TrainTicketRepository {

    private final TrainTicketMapper trainTicketMapper;
    private final StringRedisTemplate redisTemplate;

    private static final String SEAT_STOCK_KEY = "ticket:stock:";

    @Override
    public Optional<TrainTicket> findById(Long id) {
        TrainTicketPO ticketPO = trainTicketMapper.selectById(id);
        return Optional.ofNullable(BeanConvertUtil.convert(ticketPO, TrainTicket.class));
    }

    @Override
    public List<TrainTicket> findByRouteAndDate(String fromStation, String toStation, LocalDate date) {
        LambdaQueryWrapper<TrainTicketPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainTicketPO::getFromStation, fromStation)
                .eq(TrainTicketPO::getToStation, toStation)
                .eq(TrainTicketPO::getDepartDate, date)
                .orderByAsc(TrainTicketPO::getDepartTime);
        List<TrainTicketPO> ticketPOs = trainTicketMapper.selectList(wrapper);
        return BeanConvertUtil.convertList(ticketPOs, TrainTicket.class);
    }

    @Override
    public List<TrainTicket> findByTrainNumber(String trainNumber) {
        LambdaQueryWrapper<TrainTicketPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainTicketPO::getTrainNumber, trainNumber);
        List<TrainTicketPO> ticketPOs = trainTicketMapper.selectList(wrapper);
        return BeanConvertUtil.convertList(ticketPOs, TrainTicket.class);
    }

    @Override
    public List<TrainTicket> findByDepartDate(LocalDate date) {
        LambdaQueryWrapper<TrainTicketPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TrainTicketPO::getDepartDate, date)
                .orderByAsc(TrainTicketPO::getDepartTime);
        List<TrainTicketPO> ticketPOs = trainTicketMapper.selectList(wrapper);
        return BeanConvertUtil.convertList(ticketPOs, TrainTicket.class);
    }

    @Override
    public TrainTicket save(TrainTicket ticket) {
        TrainTicketPO ticketPO = BeanConvertUtil.convert(ticket, TrainTicketPO.class);
        if (ticket.getId() == null) {
            trainTicketMapper.insert(ticketPO);
        } else {
            trainTicketMapper.updateById(ticketPO);
        }
        return BeanConvertUtil.convert(ticketPO, TrainTicket.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseSeat(Long id, String seatType, Integer count) {
        if (id == null || seatType == null || count == null || count <= 0) {
            return false;
        }

        String stockKey = SEAT_STOCK_KEY + id + ":" + seatType;

        Boolean success = redisTemplate.opsForValue()
                .decrement(stockKey, count) >= 0;

        if (Boolean.TRUE.equals(success)) {
            TrainTicketPO ticketPO = trainTicketMapper.selectById(id);
            if (ticketPO != null && ticketPO.getAvailableSeats() != null) {
                int newAvailable = ticketPO.getAvailableSeats() - count;
                if (newAvailable >= 0) {
                    ticketPO.setAvailableSeats(newAvailable);
                    trainTicketMapper.updateById(ticketPO);
                    return true;
                } else {
                    redisTemplate.opsForValue().increment(stockKey, count);
                    return false;
                }
            }
        }
        return false;
    }

    @Override
    public boolean increaseSeat(Long id, String seatType, Integer count) {
        if (id == null || seatType == null || count == null || count <= 0) {
            return false;
        }

        String stockKey = SEAT_STOCK_KEY + id + ":" + seatType;
        redisTemplate.opsForValue().increment(stockKey, count);

        TrainTicketPO ticketPO = trainTicketMapper.selectById(id);
        if (ticketPO != null && ticketPO.getAvailableSeats() != null) {
            ticketPO.setAvailableSeats(ticketPO.getAvailableSeats() + count);
            trainTicketMapper.updateById(ticketPO);
        }
        return true;
    }

    @Override
    public Integer getAvailableSeats(Long id, String seatType) {
        String stockKey = SEAT_STOCK_KEY + id + ":" + seatType;
        String stock = redisTemplate.opsForValue().get(stockKey);
        return stock != null ? Integer.parseInt(stock) : 0;
    }
}