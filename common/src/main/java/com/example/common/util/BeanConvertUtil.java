package com.example.common.util;

import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Bean 转换工具类
 * <p>
 * 提供对象属性拷贝和列表转换功能，基于 Spring BeanUtils 实现
 * 主要用于 DTO、VO、Entity 等对象之间的转换
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
public class BeanConvertUtil {

    /**
     * 将源对象转换为目标类型的对象
     * <p>
     * 自动创建目标对象并拷贝同名同类型属性
     * </p>
     *
     * @param source 源对象
     * @param targetClass 目标类型
     * @param <T> 目标类型
     * @return 转换后的对象，若源对象为 null 则返回 null
     */
    public static <T> T convert(Object source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(source, target);
            return target;
        } catch (Exception e) {
            throw new RuntimeException("Bean convert error", e);
        }
    }

    /**
     * 将源对象列表转换为目标类型的对象列表
     * <p>
     * 遍历源列表并逐个转换为目标类型对象
     * </p>
     *
     * @param sourceList 源对象列表
     * @param targetClass 目标类型
     * @param <S> 源类型
     * @param <T> 目标类型
     * @return 转换后的对象列表，若源列表为 null 则返回空列表
     */
    public static <S, T> List<T> convertList(List<S> sourceList, Class<T> targetClass) {
        if (sourceList == null) {
            return new ArrayList<>();
        }
        List<T> targetList = new ArrayList<>();
        for (S source : sourceList) {
            targetList.add(convert(source, targetClass));
        }
        return targetList;
    }
}
