package top.yskc.inquiry.modules.system.application.service;

import com.baomidou.mybatisplus.extension.service.IService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryMenu;

import java.util.List;

/**
 * 菜单权限 Service 接口
 */
public interface IYcInquiryMenuService extends IService<YcInquiryMenu> {

    /**
     * 根据角色ID列表查询菜单树
     */
    List<YcInquiryMenu> getMenusByRoleIds(List<Long> roleIds);

    /**
     * 构建菜单树
     */
    List<YcInquiryMenu> buildMenuTree(List<YcInquiryMenu> menus);
}
