package top.yskc.inquiry.modules.system.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryMenu;

import java.util.List;

/**
 * 菜单权限 Mapper
 */
@Mapper
public interface YcInquiryMenuMapper extends BaseMapper<YcInquiryMenu> {

    /**
     * 根据角色ID列表查询菜单
     */
    @Select("SELECT DISTINCT m.* FROM yc_inquiry_menu m " +
            "INNER JOIN yc_inquiry_role_menu rm ON m.id = rm.menu_id " +
            "WHERE rm.role_id IN (${roleIds}) AND m.status = 1 AND m.is_deleted = 0 AND m.hidden = 0 " +
            "ORDER BY m.sort ASC")
    List<YcInquiryMenu> selectMenusByRoleIds(@Param("roleIds") String roleIds);
}
