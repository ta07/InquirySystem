package top.yskc.inquiry.modules.system.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryUser;

import java.util.List;

/**
 * 用户 Service 接口
 */
public interface IYcInquiryUserService extends IService<YcInquiryUser> {

    /**
     * 根据用户名查询用户
     */
    YcInquiryUser getByUsername(String username);

    /**
     * 根据手机号查询用户
     */
    YcInquiryUser getByPhone(String phone);

    /**
     * 分页查询用户列表
     */
    IPage<YcInquiryUser> pageList(Page<YcInquiryUser> page, String keyword);

    /**
     * 获取用户角色编码列表
     */
    List<String> getRoleCodes(Long userId);

    /**
     * 获取用户权限标识列表
     */
    List<String> getPermissions(Long userId);

    /**
     * 获取用户角色ID列表
     */
    List<Long> getRoleIds(Long userId);

    /**
     * 保存用户并绑定角色
     */
    void saveUserWithRoles(YcInquiryUser user);

    /**
     * 更新用户并重新绑定角色
     */
    void updateUserWithRoles(YcInquiryUser user);
}
