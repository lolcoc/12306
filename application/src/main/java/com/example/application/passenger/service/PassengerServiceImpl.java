package com.example.application.passenger.service;

import com.example.common.enums.ErrorCode;
import com.example.common.exception.BusinessException;
import com.example.domain.passenger.entity.Passenger;
import com.example.domain.passenger.repository.PassengerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 乘客服务实现类
 * <p>提供乘客信息的增删改查功能</p>
 *
 * @author lifei
 * @date 2026/3/19
 */
@Service
@RequiredArgsConstructor
public class PassengerServiceImpl {

    private final PassengerRepository passengerRepository;

    /**
     * 获取当前用户的乘客列表
     *
     * @param userId 用户 ID
     * @return 乘客列表
     */
    public List<Passenger> getPassengersByUserId(Long userId) {
        return passengerRepository.findByUserId(userId);
    }

    /**
     * 根据 ID 获取乘客信息
     *
     * @param id 乘客 ID
     * @param userId 用户 ID（用于权限校验）
     * @return 乘客信息
     */
    public Passenger getPassengerById(Long id, Long userId) {
        return passengerRepository.findById(id)
                .filter(passenger -> passenger.getUserId().equals(userId))
                .orElseThrow(() -> new BusinessException(ErrorCode.PASSENGER_NOT_FOUND.getCode(),
                        "乘客不存在或无权访问"));
    }

    /**
     * 添加乘客
     *
     * @param passenger 乘客信息
     * @param userId 用户 ID
     * @return 保存后的乘客信息
     */
    @Transactional(rollbackFor = Exception.class)
    public Passenger addPassenger(Passenger passenger, Long userId) {
        // 参数校验
        if (!StringUtils.hasText(passenger.getPassengerName())) {
            throw new BusinessException("乘客姓名不能为空");
        }
        if (!StringUtils.hasText(passenger.getIdNumber())) {
            throw new BusinessException("身份证号不能为空");
        }
        if (!StringUtils.hasText(passenger.getPhone())) {
            throw new BusinessException("手机号不能为空");
        }

        // 验证身份证号是否已存在
        if (passengerRepository.existsByIdNumber(passenger.getIdNumber())) {
            throw new BusinessException("该身份证号已添加");
        }

        // 设置默认值
        passenger.setUserId(userId);
        passenger.setPassengerType(passenger.getPassengerType() != null
                ? passenger.getPassengerType() : 0); // 默认为成人
        passenger.setIdType(StringUtils.hasText(passenger.getIdType())
                ? passenger.getIdType() : "ID_CARD"); // 默认为身份证
        passenger.setCreateTime(LocalDateTime.now());
        passenger.setUpdateTime(LocalDateTime.now());

        return passengerRepository.save(passenger);
    }

    /**
     * 更新乘客信息
     *
     * @param passenger 新的乘客信息
     * @param id 乘客 ID
     * @param userId 用户 ID（用于权限校验）
     * @return 更新后的乘客信息
     */
    @Transactional(rollbackFor = Exception.class)
    public Passenger updatePassenger(Passenger passenger, Long id, Long userId) {
        Passenger existingPassenger = getPassengerById(id, userId);

        // 更新字段
        if (StringUtils.hasText(passenger.getPassengerName())) {
            existingPassenger.setPassengerName(passenger.getPassengerName());
        }
        if (StringUtils.hasText(passenger.getIdType())) {
            existingPassenger.setIdType(passenger.getIdType());
        }
        if (StringUtils.hasText(passenger.getIdNumber())) {
            // 如果修改了身份证号，需要检查是否重复
            if (!existingPassenger.getIdNumber().equals(passenger.getIdNumber())
                    && passengerRepository.existsByIdNumber(passenger.getIdNumber())) {
                throw new BusinessException("该身份证号已添加");
            }
            existingPassenger.setIdNumber(passenger.getIdNumber());
        }
        if (StringUtils.hasText(passenger.getPhone())) {
            existingPassenger.setPhone(passenger.getPhone());
        }
        if (passenger.getPassengerType() != null) {
            existingPassenger.setPassengerType(passenger.getPassengerType());
        }

        existingPassenger.setUpdateTime(LocalDateTime.now());
        return passengerRepository.save(existingPassenger);
    }

    /**
     * 删除乘客
     *
     * @param id 乘客 ID
     * @param userId 用户 ID（用于权限校验）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deletePassenger(Long id, Long userId) {
        // 先查询并校验权限
        getPassengerById(id, userId);
        passengerRepository.deleteById(id);
    }
}
