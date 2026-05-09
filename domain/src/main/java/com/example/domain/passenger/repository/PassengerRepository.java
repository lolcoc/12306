package com.example.domain.passenger.repository;

import com.example.domain.passenger.entity.Passenger;

import java.util.List;
import java.util.Optional;

/**
 * 乘客数据访问接口
 * <p>
 * 定义了乘客数据的持久化操作，由基础设施层实现
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
public interface PassengerRepository {
    /**
     * 根据 ID 查询乘客
     *
     * @param id 乘客 ID
     * @return 乘客对象（可能为空）
     */
    Optional<Passenger> findById(Long id);

    /**
     * 根据用户 ID 查询乘客列表
     *
     * @param userId 用户 ID
     * @return 乘客列表
     */
    List<Passenger> findByUserId(Long userId);

    /**
     * 保存乘客
     *
     * @param passenger 乘客对象
     * @return 保存后的乘客对象
     */
    Passenger save(Passenger passenger);

    /**
     * 根据 ID 删除乘客
     *
     * @param id 乘客 ID
     */
    void deleteById(Long id);

    /**
     * 判断身份证号是否已存在
     *
     * @param idNumber 身份证号
     * @return 是否存在
     */
    boolean existsByIdNumber(String idNumber);
}
