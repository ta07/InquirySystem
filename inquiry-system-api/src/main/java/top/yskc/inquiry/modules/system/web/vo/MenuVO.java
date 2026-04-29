package top.yskc.inquiry.modules.system.web.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 菜单树 VO
 */
@Data
public class MenuVO {

    @ApiModelProperty("菜单ID")
    private Long id;

    @ApiModelProperty("父菜单ID")
    private Long parentId;

    @ApiModelProperty("菜单名称")
    private String menuName;

    @ApiModelProperty("菜单编码/权限标识")
    private String menuCode;

    @ApiModelProperty("菜单类型：1-目录 2-菜单 3-按钮")
    private Integer menuType;

    @ApiModelProperty("菜单图标")
    private String icon;

    @ApiModelProperty("路由路径")
    private String path;

    @ApiModelProperty("组件路径")
    private String component;

    @ApiModelProperty("显示排序")
    private Integer sort;

    @ApiModelProperty("是否隐藏")
    private Integer hidden;

    @ApiModelProperty("是否缓存")
    private Integer keepAlive;

    @ApiModelProperty("子菜单")
    private List<MenuVO> children;
}
