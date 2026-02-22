package org.example.springboot_project.result;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 全局统一返回结果类
 * 适配SpringBoot+Vue前后端分离项目，提供标准化的JSON返回格式
 */
@Data
@NoArgsConstructor // 新增：兼容JSON序列化/反序列化
public class Result<T> {
    // 状态码（200成功，500系统异常，400参数错误，401未授权，403禁止访问，404资源不存在）
    private Integer code;
    // 返回消息（用户友好提示）
    private String msg;
    // 返回数据（泛型支持任意类型）
    private T data;
    // 扩展：请求时间戳（便于排查问题）
    private long timestamp;

    // 构造方法私有化（推荐使用静态工厂方法创建）
    private Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.timestamp = System.currentTimeMillis(); // 自动填充当前时间戳
    }

    // ======================== 成功返回方法 ========================
    /**
     * 成功返回（带数据 + 自定义消息）
     * @param msg 自定义提示消息
     * @param data 返回数据
     * @return 统一结果对象
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    /**
     * 成功返回（仅数据，默认消息：操作成功）
     * @param data 返回数据
     * @return 统一结果对象
     */
    public static <T> Result<T> success(T data) {
        return success("操作成功", data);
    }

    /**
     * 成功返回（无数据 + 自定义消息）
     * @param msg 自定义提示消息
     * @return 统一结果对象
     */
    public static <T> Result<T> success(String msg) {
        return success(msg, null);
    }

    /**
     * 成功返回（无数据，默认消息：操作成功）
     * @return 统一结果对象
     */
    public static <T> Result<T> success() {
        return success("操作成功", null);
    }

    // ======================== 失败返回方法 ========================
    /**
     * 失败返回（自定义消息，默认状态码：500）
     * @param msg 错误提示消息
     * @return 统一结果对象
     */
    public static <T> Result<T> error(String msg) {
        return new Result<>(500, msg, null);
    }

    /**
     * 失败返回（自定义状态码 + 自定义消息）
     * @param code 错误状态码
     * @param msg 错误提示消息
     * @return 统一结果对象
     */
    public static <T> Result<T> error(Integer code, String msg) {
        // 状态码合法性校验
        if (code == null || code < 400) {
            code = 500; // 非法状态码默认设为500
        }
        return new Result<>(code, msg, null);
    }

    // ======================== 常用业务失败快捷方法 ========================
    /**
     * 参数错误返回（状态码：400）
     * @param msg 错误提示消息
     * @return 统一结果对象
     */
    public static <T> Result<T> badRequest(String msg) {
        return error(400, msg);
    }

    /**
     * 未授权返回（状态码：401）
     * @param msg 错误提示消息
     * @return 统一结果对象
     */
    public static <T> Result<T> unauthorized(String msg) {
        return error(401, msg);
    }

    /**
     * 禁止访问返回（状态码：403）
     * @param msg 错误提示消息
     * @return 统一结果对象
     */
    public static <T> Result<T> forbidden(String msg) {
        return error(403, msg);
    }

    /**
     * 资源不存在返回（状态码：404）
     * @param msg 错误提示消息
     * @return 统一结果对象
     */
    public static <T> Result<T> notFound(String msg) {
        return error(404, msg);
    }
}