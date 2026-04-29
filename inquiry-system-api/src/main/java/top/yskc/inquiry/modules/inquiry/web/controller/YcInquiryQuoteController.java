package top.yskc.inquiry.modules.inquiry.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.common.SecurityUtil;
import top.yskc.inquiry.modules.inquiry.application.service.IYcInquiryQuoteService;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquiryQuote;

import java.util.List;
import java.util.Map;

/**
 * 运费报价 Controller
 */
@RestController
@RequestMapping("/v1/inquiry/quote")
@AllArgsConstructor
@Api(value = "运费报价", tags = "运费报价接口")
public class YcInquiryQuoteController {

    private final IYcInquiryQuoteService quoteService;

    @GetMapping("/my-sheets")
    @ApiOperation("我的询价单列表（承运商视角）")
    @SaCheckPermission("inquiry:quote:my-sheets")
    public R<List<Map<String, Object>>> mySheets() {
        Long carrierId = SecurityUtil.getCurrentCarrierId();
        return R.ok(quoteService.getMySheets(carrierId));
    }

    @PostMapping("/submit")
    @ApiOperation("提交报价")
    @SaCheckPermission("inquiry:quote:submit")
    public R<?> submit(@RequestBody YcInquiryQuote quote) {
        quoteService.submitQuote(quote);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("修改报价")
    @SaCheckPermission("inquiry:quote:update")
    public R<?> update(@RequestBody YcInquiryQuote quote) {
        quoteService.submitQuote(quote);
        return R.ok();
    }

    @PostMapping("/withdraw/{id}")
    @ApiOperation("撤回报价")
    @SaCheckPermission("inquiry:quote:withdraw")
    public R<?> withdraw(@PathVariable Long id) {
        quoteService.withdraw(id);
        return R.ok();
    }
}
