package top.yskc.inquiry.config;

import cn.hutool.json.JSONUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import top.yskc.inquiry.common.SecurityUtil;
import top.yskc.inquiry.common.annotation.OperationLog;
import top.yskc.inquiry.modules.system.application.service.IYcSysLogService;
import top.yskc.inquiry.modules.system.domain.entity.YcSysLog;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志 AOP 切面
 */
@Slf4j
@Aspect
@Component
@AllArgsConstructor
public class LogAspect {

    private final IYcSysLogService sysLogService;

    @Around("@annotation(top.yskc.inquiry.common.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long start = System.currentTimeMillis();

        // 获取方法上的注解
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        OperationLog annotation = method.getAnnotation(OperationLog.class);

        // 执行目标方法
        Object result = point.proceed();

        long executeTime = System.currentTimeMillis() - start;

        // 异步保存日志
        saveLog(annotation, point, result, executeTime);

        return result;
    }

    @Async("taskExecutor")
    public void saveLog(OperationLog annotation, ProceedingJoinPoint point, Object result, long executeTime) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }

            HttpServletRequest request = attributes.getRequest();

            YcSysLog sysLog = new YcSysLog();
            sysLog.setTenantId(SecurityUtil.getCurrentTenantId());
            sysLog.setLogType(annotation.type());
            sysLog.setTitle(annotation.value());
            sysLog.setMethod(point.getTarget().getClass().getName() + "." + point.getSignature().getName() + "()");
            sysLog.setRequestUrl(request.getRequestURI());
            sysLog.setIp(getClientIp(request));
            sysLog.setExecuteTime(executeTime);
            sysLog.setCreateUser(SecurityUtil.getCurrentUserId());
            sysLog.setCreateTime(LocalDateTime.now());
            sysLog.setStatus(1);
            sysLog.setIsDeleted(0);

            // 请求参数
            if (annotation.recordParams()) {
                try {
                    Object[] args = point.getArgs();
                    if (args != null && args.length > 0) {
                        sysLog.setRequestParams(JSONUtil.toJsonStr(args[0]));
                    }
                } catch (Exception e) {
                    sysLog.setRequestParams("[参数序列化失败]");
                }
            }

            // 响应数据
            if (annotation.recordResponse()) {
                try {
                    sysLog.setResponseData(JSONUtil.toJsonStr(result));
                } catch (Exception e) {
                    sysLog.setResponseData("[响应序列化失败]");
                }
            }

            sysLogService.save(sysLog);
        } catch (Exception e) {
            log.error("[LogAspect] 保存操作日志失败: {}", e.getMessage());
        }
    }

    /**
     * 获取客户端真实 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
