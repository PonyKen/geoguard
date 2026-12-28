package com.geoguard.common;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器：统一拦截所有 Controller 抛出的异常，转成标准 Result<Void> JSON 返回。
 */
@RestControllerAdvice       // 关键注解：对全项目所有 @RestController 生效的全局“异常安全网”
public class GlobalExceptionHandler {
    /**
     * 1. 捕获业务参数校验异常（例如 Service 里手写的 throw new IllegalArgumentException("经纬度不合法")）
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgument(IllegalArgumentException e) {
        return Result.fail(400, e.getMessage());
    }

    /**
     * 2. 捕获数据库唯一键冲突（例如重复插入同一个 station_code 站号）
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicateKey(DuplicateKeyException e) {
        return Result.fail(400, "数据已存在，请勿重复提交");
    }

    /**
     * 3. 捕获缺少必填 URL 参数（例如访问 /by-province 但没传 ?province=...）
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingParam(MissingServletRequestParameterException e) {
        return Result.fail(400, "缺少必填参数: " + e.getParameterName());
    }

    /**
     * 捕获 404 接口或静态资源不存在（含浏览器自动请求的 favicon.ico，不打印错误堆栈）
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<Void> handleNotFound(NoResourceFoundException e) {
        return Result.fail(404, "接口或资源不存在: " + e.getResourcePath());
    }

    /**
     * 4. 兜底：捕获所有其他未预料的系统异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        e.printStackTrace(); // 控制台打印详细堆栈，方便开发排查
        return Result.fail(500, "服务器内部错误: " + e.getMessage());
    }
}
