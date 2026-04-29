package top.yskc.inquiry.modules.system.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryMenuService;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryRoleService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryMenu;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryRole;
import top.yskc.inquiry.modules.system.web.dto.AssignRoleMenuDTO;

import java.util.List;

/**
 * 角色管理 Controller
 */
@RestController
@RequestMapping("/v1/system/role")
@AllArgsConstructor
@Api(value = "角色管理", tags = "角色管理接口")
public class YcInquiryRoleController {

    private final IYcInquiryRoleService roleService;
    private final IYcInquiryMenuService menuService;

    @GetMapping("/list")
    @ApiOperation("角色列表")
    @SaCheckPermission("system:role:list")
    public R<List<YcInquiryRole>> list() {
        return R.ok(roleService.list());
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("角色详情")
    @SaCheckPermission("system:role:list")
    public R<YcInquiryRole> detail(@PathVariable Long id) {
        return R.ok(roleService.getById(id));
    }

    @PostMapping("/create")
    @ApiOperation("新增角色")
    @SaCheckPermission("system:role:create")
    public R<?> create(@RequestBody YcInquiryRole role) {
        roleService.save(role);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("编辑角色")
    @SaCheckPermission("system:role:update")
    public R<?> update(@RequestBody YcInquiryRole role) {
        roleService.updateById(role);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除角色")
    @SaCheckPermission("system:role:delete")
    public R<?> delete(@PathVariable Long id) {
        YcInquiryRole role = new YcInquiryRole();
        role.setId(id);
        role.setIsDeleted(1);
        roleService.updateById(role);
        return R.ok();
    }

    @GetMapping("/menus/{roleId}")
    @ApiOperation("获取角色已分配的菜单ID列表")
    @SaCheckPermission("system:role:list")
    public R<List<Long>> getRoleMenus(@PathVariable Long roleId) {
        return R.ok(roleService.getRoleMenuIds(roleId));
    }

    @PostMapping("/assign-menus")
    @ApiOperation("为角色分配菜单权限")
    @SaCheckPermission("system:role:update")
    public R<?> assignMenus(@RequestBody AssignRoleMenuDTO dto) {
        roleService.assignRoleMenus(dto.getRoleId(), dto.getMenuIds());
        return R.ok();
    }
}
