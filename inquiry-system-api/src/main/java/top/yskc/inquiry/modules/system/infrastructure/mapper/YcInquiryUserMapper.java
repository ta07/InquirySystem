package top.yskc.inquiry.modules.system.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryUser;

import java.util.List;

/**
 * 用户 Mapper
 */
@Mapper
public interface YcInquiryUserMapper extends BaseMapper<YcInquiryUser> {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM yc_inquiry_user WHERE username = #{username} AND is_deleted = 0 LIMIT 1")
    YcInquiryUser selectByUsername(@Param("username") String username);

    /**
     * 根据手机号查询用户
     */
    @Select("SELECT * FROM yc_inquiry_user WHERE phone = #{phone} AND is_deleted = 0 LIMIT 1")
    YcInquiryUser selectByPhone(@Param("phone") String phone);

    /**
     * 查询用户角色编码列表
     */
    @Select("SELECT r.role_code FROM yc_inquiry_role r " +
            "INNER JOIN yc_inquiry_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.status = 1 AND r.is_deleted = 0")
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    /**
     * 查询用户权限标识列表
     */
    @Select("SELECT m.menu_code FROM yc_inquiry_menu m " +
            "INNER JOIN yc_inquiry_role_menu rm ON m.id = rm.menu_id " +
            "INNER JOIN yc_inquiry_user_role ur ON rm.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND m.status = 1 AND m.is_deleted = 0 AND m.menu_code IS NOT NULL")
    List<String> selectPermissionsByUserId(@Param("userId") Long userId);

    /**
     * 查询用户角色ID列表
     */
    @Select("SELECT r.id FROM yc_inquiry_role r " +
            "INNER JOIN yc_inquiry_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.status = 1 AND r.is_deleted = 0")
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    /**
     * 查询用户角色名称列表
     */
    @Select("SELECT r.role_name FROM yc_inquiry_role r " +
            "INNER JOIN yc_inquiry_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.status = 1 AND r.is_deleted = 0")
    List<String> selectRoleNamesByUserId(@Param("userId") Long userId);

    /**
     * 删除用户角色关联
     */
    @Delete("DELETE FROM yc_inquiry_user_role WHERE user_id = #{userId}")
    void deleteUserRoles(@Param("userId") Long userId);

    /**
     * 批量插入用户角色关联
     */
    void insertUserRoles(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);
}
