package top.yskc.inquiry.modules.system.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单权限实体
 */
@Data
@TableName("yc_inquiry_menu")
@ApiModel(value = "菜单权限", description = "菜单权限表")
public class YcInquiryMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("租户ID")
    private String tenantId;

    @ApiModelProperty("父菜单ID，0为顶级菜单")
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

    @ApiModelProperty("是否隐藏：0-显示 1-隐藏")
    private Integer hidden;

    @ApiModelProperty("是否缓存：0-不缓存 1-缓存")
    private Integer keepAlive;

    @ApiModelProperty("创建人")
    private Long createUser;

    @ApiModelProperty("创建部门")
    private Long createDept;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("修改人")
    private Long updateUser;

    @ApiModelProperty("修改时间")
    private LocalDateTime updateTime;

    @ApiModelProperty("状态，1-有效，0-无效")
    private Integer status;

    @ApiModelProperty("是否已删除，1-是，0-否")
    private Integer isDeleted;

    @TableField(exist = false)
    @ApiModelProperty("子菜单列表")
    private List<YcInquiryMenu> children;
}
