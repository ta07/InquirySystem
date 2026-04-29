package top.yskc.inquiry.modules.system.application.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryMenuService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryMenu;
import top.yskc.inquiry.modules.system.infrastructure.mapper.YcInquiryMenuMapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单权限 Service 实现
 */
@Service
public class YcInquiryMenuServiceImpl extends ServiceImpl<YcInquiryMenuMapper, YcInquiryMenu> implements IYcInquiryMenuService {

    @Override
    public List<YcInquiryMenu> getMenusByRoleIds(List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return new ArrayList<>();
        }
        String roleIdStr = roleIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        return baseMapper.selectMenusByRoleIds(roleIdStr);
    }

    @Override
    public List<YcInquiryMenu> buildMenuTree(List<YcInquiryMenu> menus) {
        List<YcInquiryMenu> tree = new ArrayList<>();
        for (YcInquiryMenu menu : menus) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                tree.add(findChildren(menu, menus));
            }
        }
        tree.sort(Comparator.comparing(m -> m.getSort() == null ? 0 : m.getSort()));
        return tree;
    }

    private YcInquiryMenu findChildren(YcInquiryMenu parent, List<YcInquiryMenu> menus) {
        List<YcInquiryMenu> children = new ArrayList<>();
        for (YcInquiryMenu menu : menus) {
            if (parent.getId().equals(menu.getParentId())) {
                children.add(findChildren(menu, menus));
            }
        }
        children.sort(Comparator.comparing(m -> m.getSort() == null ? 0 : m.getSort()));
        parent.setChildren(children);
        return parent;
    }
}
