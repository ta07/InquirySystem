package top.yskc.inquiry.modules.inquiry.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.inquiry.application.service.IYcInquirySheetService;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheet;

import javax.validation.Valid;
import java.util.Map;

/**
 * 运输询价单 Controller
 */
@RestController
@RequestMapping("/v1/inquiry/sheet")
@AllArgsConstructor
@Api(value = "运输询价单", tags = "运输询价单接口")
public class YcInquirySheetController {

    private final IYcInquirySheetService sheetService;

    @GetMapping("/list")
    @ApiOperation("询价单列表")
    @SaCheckPermission("inquiry:sheet:list")
    public R<?> list(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Integer status) {
        return R.ok(sheetService.pageList(new Page<>(current, size), keyword, status));
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("询价单详情")
    @SaCheckPermission("inquiry:sheet:list")
    public R<YcInquirySheet> detail(@PathVariable Long id) {
        return R.ok(sheetService.getById(id));
    }

    @PostMapping("/create")
    @ApiOperation("创建询价单")
    @SaCheckPermission("inquiry:sheet:create")
    public R<?> create(@Valid @RequestBody YcInquirySheet sheet) {
        sheetService.createSheet(sheet);
        return R.ok(sheet);
    }

    @PostMapping("/update")
    @ApiOperation("编辑询价单")
    @SaCheckPermission("inquiry:sheet:update")
    public R<?> update(@Valid @RequestBody YcInquirySheet sheet) {
        sheetService.updateById(sheet);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除询价单")
    @SaCheckPermission("inquiry:sheet:delete")
    public R<?> delete(@PathVariable Long id) {
        YcInquirySheet sheet = new YcInquirySheet();
        sheet.setId(id);
        sheet.setIsDeleted(1);
        sheetService.updateById(sheet);
        return R.ok();
    }

    @PostMapping("/submit/{id}")
    @ApiOperation("提交审批")
    @SaCheckPermission("inquiry:sheet:submit")
    public R<?> submit(@PathVariable Long id) {
        YcInquirySheet sheet = sheetService.getById(id);
        if (sheet == null || sheet.getStatus() != 1) {
            return R.fail("当前状态不允许提交审批");
        }
        sheet.setStatus(2);
        sheetService.updateById(sheet);
        return R.ok();
    }

    @PostMapping("/approve")
    @ApiOperation("审批通过/驳回")
    @SaCheckPermission("inquiry:sheet:approve")
    public R<?> approve(@RequestBody Map<String, Object> params) {
        Long sheetId = Long.valueOf(params.get("sheetId").toString());
        Integer approveStatus = Integer.valueOf(params.get("approveStatus").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : null;
        sheetService.approve(sheetId, approveStatus, remark);
        return R.ok();
    }

    @PostMapping("/publish/{id}")
    @ApiOperation("发布询价")
    @SaCheckPermission("inquiry:sheet:publish")
    public R<?> publish(@PathVariable Long id) {
        sheetService.publish(id);
        return R.ok();
    }

    @PostMapping("/close/{id}")
    @ApiOperation("截止报价")
    @SaCheckPermission("inquiry:sheet:close")
    public R<?> close(@PathVariable Long id) {
        sheetService.closeSheet(id);
        return R.ok();
    }

    @PostMapping("/abort/{id}")
    @ApiOperation("废标")
    @SaCheckPermission("inquiry:sheet:abort")
    public R<?> abort(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> params) {
        String reason = params != null && params.get("reason") != null ? params.get("reason").toString() : null;
        sheetService.abort(id, reason);
        return R.ok();
    }
}
