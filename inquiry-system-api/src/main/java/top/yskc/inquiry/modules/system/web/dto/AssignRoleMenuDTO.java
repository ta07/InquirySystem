package top.yskc.inquiry.modules.system.web.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 角色分配菜单权限 DTO
 */
@Data
@ApiModel("角色分配菜单权限")
public class AssignRoleMenuDTO {

    @ApiModelProperty("角色ID")
    private Long roleId;

    @ApiModelProperty("菜单ID列表")
    private List<Long> menuIds;
}
