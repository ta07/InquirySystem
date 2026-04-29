package top.yskc.inquiry.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * <p>
 * 标注在 Controller 方法上，自动记录操作日志到 yc_sys_log 表。
 * </p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /**
     * 日志标题/操作描述
     */
    String value() default "";

    /**
     * 日志类型：login-登录操作、business-业务操作、system-系统管理、other-其他
     */
    String type() default "business";

    /**
     * 是否记录请求参数
     */
    boolean recordParams() default true;

    /**
     * 是否记录响应数据
     */
    boolean recordResponse() default false;
}
