package top.yskc.inquiry.modules.system.application.service;

import com.baomidou.mybatisplus.extension.service.IService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryRole;

import java.util.List;

/**
 * 角色 Service 接口
 */
public interface IYcInquiryRoleService extends IService<YcInquiryRole> {

    /**
     * 获取角色已分配的菜单ID列表
     */
    List<Long> getRoleMenuIds(Long roleId);

    /**
     * 为角色分配菜单权限
     */
    void assignRoleMenus(Long roleId, List<Long> menuIds);
}
