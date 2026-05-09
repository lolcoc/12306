package com.example.common.enums;

import lombok.Getter;

/**
 * 统一错误码枚举类
 * <p>
 * 定义了系统中所有业务场景的错误码和错误消息
 * 错误码按业务模块分类：
 * - 1xxx: 用户认证相关
 * - 2xxx: 车票相关
 * - 3xxx: 线路相关
 * - 4xxx: 订单相关
 * - 5xxx: 乘客相关
 * </p>
 *
 * @author lifei
 * @date 2026/3/16
 */
@Getter
public enum ErrorCode {
    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),

    // ========== 用户认证模块 (1001-1099) ==========
    /**
     * 登录失败
     */
    LOGIN_FAILED(1001, "登录失败"),
    /**
     * Token 无效或已过期
     */
    TOKEN_INVALID(1002, "Token 无效或已过期"),
    /**
     * 用户不存在
     */
    USER_NOT_EXIST(1003, "用户不存在"),
    /**
     * 密码错误
     */
    PASSWORD_ERROR(1004, "密码错误"),
    /**
     * 验证码错误
     */
    VERIFICATION_CODE_ERROR(1005, "验证码错误"),

    // ========== 车票模块 (2001-2099) ==========
    /**
     * 车次不存在
     */
    TICKET_NOT_FOUND(2001, "车次不存在"),
    /**
     * 车票已售罄
     */
    TICKET_SOLD_OUT(2002, "车票已售罄"),
    /**
     * 抢票失败
     */
    TICKET_GRAB_FAILED(2003, "抢票失败"),
    /**
     * 该席别不可用
     */
    SEAT_TYPE_NOT_AVAILABLE(2004, "该席别不可用"),

    // ========== 线路模块 (3001-3099) ==========
    /**
     * 线路不存在
     */
    ROUTE_NOT_FOUND(3001, "线路不存在"),
    /**
     * 线路已存在
     */
    ROUTE_ALREADY_EXISTS(3002, "线路已存在"),
    /**
     * 车站不存在
     */
    STATION_NOT_FOUND(3003, "车站不存在"),

    // ========== 订单模块 (4001-4099) ==========
    /**
     * 订单不存在
     */
    ORDER_NOT_FOUND(4001, "订单不存在"),
    /**
     * 订单已取消
     */
    ORDER_CANCELLED(4002, "订单已取消"),
    /**
     * 订单已支付
     */
    ORDER_PAID(4003, "订单已支付"),

    // ========== 乘客模块 (5001-5099) ==========
    /**
     * 乘客不存在
     */
    PASSENGER_NOT_FOUND(5001, "乘客不存在"),
    /**
     * 乘客信息已存在
     */
    PASSENGER_ALREADY_EXISTS(5002, "乘客信息已存在"),
    /**
     * 身份证号格式不正确
     */
    ID_NUMBER_INVALID(5003, "身份证号格式不正确");

    /**
     * 错误码
     */
    private final Integer code;
    /**
     * 错误消息
     */
    private final String message;

    /**
     * 构造函数
     *
     * @param code 错误码
     * @param message 错误消息
     */
    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
