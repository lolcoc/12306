package com.example.infrastructure.passenger.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.util.BeanConvertUtil;
import com.example.domain.passenger.entity.Passenger;
import com.example.domain.passenger.repository.PassengerRepository;
import com.example.infrastructure.passenger.mapper.PassengerMapper;
import com.example.infrastructure.passenger.po.PassengerPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * @author lifei
 * @date 2026/3/16
 */
@Component
@RequiredArgsConstructor
public class PassengerRepositoryImpl implements PassengerRepository {

    private final PassengerMapper passengerMapper;

    @Override
    public Optional<Passenger> findById(Long id) {
        PassengerPO passengerPO = passengerMapper.selectById(id);
        return Optional.ofNullable(BeanConvertUtil.convert(passengerPO, Passenger.class));
    }

    @Override
    public List<Passenger> findByUserId(Long userId) {
        LambdaQueryWrapper<PassengerPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PassengerPO::getUserId, userId);
        List<PassengerPO> passengerPOs = passengerMapper.selectList(wrapper);
        return BeanConvertUtil.convertList(passengerPOs, Passenger.class);
    }

    @Override
    public Passenger save(Passenger passenger) {
        PassengerPO passengerPO = BeanConvertUtil.convert(passenger, PassengerPO.class);
        if (passenger.getId() == null) {
            passengerMapper.insert(passengerPO);
        } else {
            passengerMapper.updateById(passengerPO);
        }
        return BeanConvertUtil.convert(passengerPO, Passenger.class);
    }

    @Override
    public void deleteById(Long id) {
        passengerMapper.deleteById(id);
    }

    @Override
    public boolean existsByIdNumber(String idNumber) {
        LambdaQueryWrapper<PassengerPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PassengerPO::getIdNumber, idNumber);
        return passengerMapper.selectCount(wrapper) > 0;
    }
}