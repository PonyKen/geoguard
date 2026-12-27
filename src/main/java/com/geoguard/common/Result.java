package com.geoguard.common;

import lombok.Data;

/**
 * 全局统一接口返回体（对应 TS 的 Result<T>）
 *
 * @param <T> data 的数据类型，由调用时决定（可以是 Map、List、String、VO 等）
 */
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;

    /**
     * 成功返回（带数据）
     */
    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("success");
        r.setData(data);
        return r;
    }

    /**
     * 成功返回（不带数据，常用于删除/修改接口）
     */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /**
     * 失败返回（自定义状态码和错误提示）
     */
    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }
}
