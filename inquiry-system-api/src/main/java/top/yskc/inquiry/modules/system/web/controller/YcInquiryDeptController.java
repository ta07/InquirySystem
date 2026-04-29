package top.yskc.inquiry.modules.system.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryDeptService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryDept;

import java.util.List;

/**
 * 部门管理 Controller
 */
@RestController
@RequestMapping("/v1/system/dept")
@AllArgsConstructor
@Api(value = "部门管理", tags = "部门管理接口")
public class YcInquiryDeptController {

    private final IYcInquiryDeptService deptService;

    @GetMapping("/list")
    @ApiOperation("部门列表")
    @SaCheckPermission("system:dept:list")
    public R<List<YcInquiryDept>> list() {
        return R.ok(deptService.list());
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("部门详情")
    @SaCheckPermission("system:dept:list")
    public R<YcInquiryDept> detail(@PathVariable Long id) {
        return R.ok(deptService.getById(id));
    }

    @PostMapping("/create")
    @ApiOperation("新增部门")
    @SaCheckPermission("system:dept:create")
    public R<?> create(@RequestBody YcInquiryDept dept) {
        deptService.save(dept);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("编辑部门")
    @SaCheckPermission("system:dept:update")
    public R<?> update(@RequestBody YcInquiryDept dept) {
        deptService.updateById(dept);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除部门")
    @SaCheckPermission("system:dept:delete")
    public R<?> delete(@PathVariable Long id) {
        YcInquiryDept dept = new YcInquiryDept();
        dept.setId(id);
        dept.setIsDeleted(1);
        deptService.updateById(dept);
        return R.ok();
    }
}
