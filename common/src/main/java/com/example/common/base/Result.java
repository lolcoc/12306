package com.example.common.base;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果封装类
 * <p>
 * 用于封装所有 HTTP 请求的响应结果，提供统一的返回格式
 * 包含状态码、消息和数据三部分
 * </p>
 *
 * @param <T> 数据类型
 * @author lifei
 * @date 2026/3/16
 */
@Data
public class Result<T> implements Serializable {
    /**
     * 响应状态码
     */
    private Integer code;
    /**
     * 响应消息
     */
    private String message;
    /**
     * 响应数据
     */
    private T data;

    /**
     * 返回成功响应（无数据）
     *
     * @param <T> 数据类型
     * @return 成功响应结果
     */
    public static <T> Result<T> success() {
        return result(200, "操作成功", null);
    }

    /**
     * 返回成功响应（带数据）
     *
     * @param data 响应数据
     * @param <T> 数据类型
     * @return 成功响应结果
     */
    public static <T> Result<T> success(T data) {
        return result(200, "操作成功", data);
    }

    /**
     * 返回失败响应（默认错误码 500）
     *
     * @param message 错误消息
     * @param <T> 数据类型
     * @return 失败响应结果
     */
    public static <T> Result<T> fail(String message) {
        return result(500, message, null);
    }

    /**
     * 返回失败响应（指定错误码）
     *
     * @param code 错误码
     * @param message 错误消息
     * @param <T> 数据类型
     * @return 失败响应结果
     */
    public static <T> Result<T> fail(Integer code, String message) {
        return result(code, message, null);
    }

    /**
     * 构建响应结果
     *
     * @param code 状态码
     * @param message 消息
     * @param data 数据
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> Result<T> result(Integer code, String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(data);
        return result;
    }
}
