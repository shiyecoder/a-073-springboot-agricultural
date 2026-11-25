package com.farm.product.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应结果封装类
 * <p>
 * 所有接口统一返回该格式的JSON数据，方便前端统一处理响应。
 * 格式示例：
 * {
 *   "code": 200,
 *   "message": "操作成功",
 *   "data": { ... }
 * }
 * </p>
 * <p>
 * 状态码约定：
 * - 200：操作成功
 * - 400：请求参数错误
 * - 401：未登录或Token过期
 * - 403：无权限
 * - 500：服务器内部错误
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /**
     * 响应状态码
     */
    private Integer code;

    /**
     * 响应提示消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    // ==================== 成功响应 ====================

    /**
     * 成功响应（无数据）
     *
     * @return 成功的Result对象
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 成功响应（带数据）
     *
     * @param data 响应数据
     * @return 成功的Result对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 成功响应（自定义消息和数据）
     *
     * @param message 提示消息
     * @param data    响应数据
     * @return 成功的Result对象
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    // ==================== 失败响应 ====================

    /**
     * 失败响应（默认消息）
     *
     * @return 失败的Result对象
     */
    public static <T> Result<T> error() {
        return new Result<>(500, "操作失败", null);
    }

    /**
     * 失败响应（自定义消息）
     *
     * @param message 错误提示消息
     * @return 失败的Result对象
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 失败响应（自定义状态码和消息）
     *
     * @param code    错误状态码
     * @param message 错误提示消息
     * @return 失败的Result对象
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

}
