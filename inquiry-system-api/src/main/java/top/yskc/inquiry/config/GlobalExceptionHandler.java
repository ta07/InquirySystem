package top.yskc.inquiry.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import top.yskc.inquiry.common.BizException;
import top.yskc.inquiry.common.R;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Sa-Token 未登录异常 —— 必须在 Exception 之前声明
     */
    @ExceptionHandler(NotLoginException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public R<?> handleNotLogin(NotLoginException e) {
        log.warn("[Auth] 未登录: type={}, message={}", e.getType(), e.getMessage());
        return R.fail(401, "未登录或登录已过期，请重新登录");
    }

    /**
     * Sa-Token 无权限异常
     */
    @ExceptionHandler(NotPermissionException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public R<?> handleNotPermission(NotPermissionException e) {
        log.warn("[Auth] 无权限: permission={}, message={}", e.getPermission(), e.getMessage());
        return R.fail(403, "无权访问该资源");
    }

    /**
     * 业务异常
     */
    @ExceptionHandler(BizException.class)
    public R<?> handleBizException(BizException e) {
        log.warn("[Biz] 业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /**
     * 运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public R<?> handleRuntime(RuntimeException e) {
        log.error("[Runtime] 运行时异常: {}", e.getMessage(), e);
        return R.fail(e.getMessage());
    }

    /**
     * 兜底异常
     */
    @ExceptionHandler(Exception.class)
    public R<?> handleException(Exception e) {
        log.error("[Sys] 系统异常: {}", e.getMessage(), e);
        return R.fail("系统异常，请联系管理员");
    }
}
