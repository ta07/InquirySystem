package top.yskc.inquiry.modules.system.application.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryRoleService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryRole;
import top.yskc.inquiry.modules.system.infrastructure.mapper.YcInquiryRoleMapper;

import java.util.List;

/**
 * 角色 Service 实现
 */
@Service
public class YcInquiryRoleServiceImpl extends ServiceImpl<YcInquiryRoleMapper, YcInquiryRole> implements IYcInquiryRoleService {

    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        return baseMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoleMenus(Long roleId, List<Long> menuIds) {
        baseMapper.deleteRoleMenus(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            baseMapper.insertRoleMenus(roleId, menuIds);
        }
    }
}
