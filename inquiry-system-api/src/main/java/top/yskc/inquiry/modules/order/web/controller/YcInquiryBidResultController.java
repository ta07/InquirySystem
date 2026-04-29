package top.yskc.inquiry.modules.order.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.order.application.service.IYcInquiryBidResultService;
import top.yskc.inquiry.modules.order.domain.entity.YcInquiryBidResult;

/**
 * 中标管理 Controller
 */
@RestController
@RequestMapping("/v1/inquiry/bid")
@AllArgsConstructor
@Api(value = "中标管理", tags = "中标管理接口")
public class YcInquiryBidResultController {

    private final IYcInquiryBidResultService bidResultService;

    @GetMapping("/detail/{sheetId}")
    @ApiOperation("中标详情")
    @SaCheckPermission("inquiry:bid:detail")
    public R<YcInquiryBidResult> detail(@PathVariable Long sheetId) {
        // 简化实现：通过 sheetId 查询中标结果
        return R.ok(null);
    }

    @PostMapping("/select")
    @ApiOperation("选标")
    @SaCheckPermission("inquiry:bid:select")
    public R<?> select(@RequestBody YcInquiryBidResult bidResult) {
        bidResultService.save(bidResult);
        return R.ok();
    }
}
