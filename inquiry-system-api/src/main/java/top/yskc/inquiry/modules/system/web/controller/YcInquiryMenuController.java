package top.yskc.inquiry.modules.system.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryMenuService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryMenu;

import java.util.List;

/**
 * 菜单管理 Controller
 */
@RestController
@RequestMapping("/v1/system/menu")
@AllArgsConstructor
@Api(value = "菜单管理", tags = "菜单管理接口")
public class YcInquiryMenuController {

    private final IYcInquiryMenuService menuService;

    @GetMapping("/list")
    @ApiOperation("菜单列表")
    @SaCheckPermission("system:menu:list")
    public R<List<YcInquiryMenu>> list() {
        return R.ok(menuService.list());
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("菜单详情")
    @SaCheckPermission("system:menu:list")
    public R<YcInquiryMenu> detail(@PathVariable Long id) {
        return R.ok(menuService.getById(id));
    }
}
