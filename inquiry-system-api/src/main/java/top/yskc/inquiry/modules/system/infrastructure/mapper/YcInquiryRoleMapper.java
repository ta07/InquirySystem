package top.yskc.inquiry.modules.system.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryRole;

import java.util.List;

/**
 * 角色 Mapper
 */
@Mapper
public interface YcInquiryRoleMapper extends BaseMapper<YcInquiryRole> {

    /**
     * 查询角色已分配的菜单ID列表
     */
    @Select("SELECT menu_id FROM yc_inquiry_role_menu WHERE role_id = #{roleId}")
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 删除角色的菜单关联
     */
    @Delete("DELETE FROM yc_inquiry_role_menu WHERE role_id = #{roleId}")
    void deleteRoleMenus(@Param("roleId") Long roleId);

    /**
     * 批量插入角色菜单关联
     */
    void insertRoleMenus(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);
}
