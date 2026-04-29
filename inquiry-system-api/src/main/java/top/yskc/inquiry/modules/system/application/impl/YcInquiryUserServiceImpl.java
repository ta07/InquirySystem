package top.yskc.inquiry.modules.system.application.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryUserService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryUser;
import top.yskc.inquiry.modules.system.infrastructure.mapper.YcInquiryUserMapper;

import java.util.List;

/**
 * 用户 Service 实现
 */
@Service
public class YcInquiryUserServiceImpl extends ServiceImpl<YcInquiryUserMapper, YcInquiryUser> implements IYcInquiryUserService {

    @Override
    public YcInquiryUser getByUsername(String username) {
        return baseMapper.selectByUsername(username);
    }

    @Override
    public YcInquiryUser getByPhone(String phone) {
        return baseMapper.selectByPhone(phone);
    }

    @Override
    public IPage<YcInquiryUser> pageList(Page<YcInquiryUser> page, String keyword) {
        LambdaQueryWrapper<YcInquiryUser> wrapper = new LambdaQueryWrapper<>();
        // 显示所有数据（含已删除），用于前端灰色标记
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(YcInquiryUser::getUsername, keyword)
                    .or()
                    .like(YcInquiryUser::getRealName, keyword)
                    .or()
                    .like(YcInquiryUser::getPhone, keyword));
        }
        wrapper.orderByDesc(YcInquiryUser::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<String> getRoleCodes(Long userId) {
        return baseMapper.selectRoleCodesByUserId(userId);
    }

    @Override
    public List<String> getPermissions(Long userId) {
        return baseMapper.selectPermissionsByUserId(userId);
    }

    @Override
    public List<Long> getRoleIds(Long userId) {
        return baseMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    public void saveUserWithRoles(YcInquiryUser user) {
        baseMapper.insert(user);
        List<Long> roleIds = user.getRoleIds();
        if (roleIds != null && !roleIds.isEmpty()) {
            baseMapper.insertUserRoles(user.getId(), roleIds);
        }
    }

    @Override
    public void updateUserWithRoles(YcInquiryUser user) {
        // 判断是否有实际的用户表字段需要更新（排除@TableField(exist=false)的虚拟字段）
        boolean hasFieldToUpdate = user.getUsername() != null || user.getRealName() != null
                || user.getPhone() != null || user.getEmail() != null
                || user.getDeptId() != null || user.getStatus() != null
                || user.getPassword() != null || user.getAvatar() != null
                || user.getTenantId() != null || user.getCarrierId() != null
                || user.getPortalUid() != null || user.getIsDeleted() != null;
        if (hasFieldToUpdate) {
            baseMapper.updateById(user);
        }
        List<Long> roleIds = user.getRoleIds();
        if (roleIds != null) {
            baseMapper.deleteUserRoles(user.getId());
            if (!roleIds.isEmpty()) {
                baseMapper.insertUserRoles(user.getId(), roleIds);
            }
        }
    }
}
