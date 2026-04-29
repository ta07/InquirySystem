package top.yskc.inquiry.common;

import cn.dev33.satoken.stp.StpUtil;

/**
 * 安全工具类
 */
public class SecurityUtil {

    /**
     * 获取当前登录用户ID
     */
    public static Long getCurrentUserId() {
        try {
            return StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取当前租户ID
     */
    public static String getCurrentTenantId() {
        try {
            Object tenantId = StpUtil.getSession().get("tenantId");
            return tenantId != null ? tenantId.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取当前用户名
     */
    public static String getCurrentUsername() {
        try {
            Object username = StpUtil.getSession().get("username");
            return username != null ? username.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取当前用户真实姓名
     */
    public static String getCurrentRealName() {
        try {
            Object realName = StpUtil.getSession().get("realName");
            return realName != null ? realName.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取当前用户关联的承运商ID
     */
    public static Long getCurrentCarrierId() {
        try {
            Object carrierId = StpUtil.getSession().get("carrierId");
            return carrierId != null ? Long.valueOf(carrierId.toString()) : null;
        } catch (Exception e) {
            return null;
        }
    }
}
