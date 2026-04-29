package top.yskc.inquiry.config;

import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 权限/角色接口实现
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        @SuppressWarnings("unchecked")
        List<String> permissions = (List<String>) StpUtil.getSessionByLoginId(loginId).get("permissions");
        return permissions != null ? permissions : new ArrayList<>();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) StpUtil.getSessionByLoginId(loginId).get("roles");
        return roles != null ? roles : new ArrayList<>();
    }
}
