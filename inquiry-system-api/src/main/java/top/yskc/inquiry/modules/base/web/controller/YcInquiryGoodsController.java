package top.yskc.inquiry.modules.base.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;

import javax.validation.Valid;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import top.yskc.inquiry.common.BizException;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryGoodsService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryGoods;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheetDetail;
import top.yskc.inquiry.modules.inquiry.infrastructure.mapper.YcInquirySheetDetailMapper;

/**
 * 货品管理 Controller
 */
@RestController
@RequestMapping("/v1/base/goods")
@AllArgsConstructor
@Api(value = "货品管理", tags = "货品管理接口")
public class YcInquiryGoodsController {

    private final IYcInquiryGoodsService goodsService;
    private final YcInquirySheetDetailMapper sheetDetailMapper;

    @GetMapping("/list")
    @ApiOperation("货品列表")
    @SaCheckPermission("base:goods:list")
    public R<?> list(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Long categoryId,
                     @RequestParam(required = false) Integer isFragile,
                     @RequestParam(required = false) Integer isLiquid) {
        return R.ok(goodsService.pageList(new Page<>(current, size), keyword, categoryId, isFragile, isLiquid));
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("货品详情")
    @SaCheckPermission("base:goods:list")
    public R<YcInquiryGoods> detail(@PathVariable Long id) {
        return R.ok(goodsService.getById(id));
    }

    @PostMapping("/create")
    @ApiOperation("新增货品")
    @SaCheckPermission("base:goods:create")
    public R<?> create(@Valid @RequestBody YcInquiryGoods goods) {
        goodsService.save(goods);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("编辑货品")
    @SaCheckPermission("base:goods:update")
    public R<?> update(@Valid @RequestBody YcInquiryGoods goods) {
        goodsService.updateById(goods);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除货品")
    @SaCheckPermission("base:goods:delete")
    public R<?> delete(@PathVariable Long id) {
        LambdaQueryWrapper<YcInquirySheetDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(YcInquirySheetDetail::getGoodsId, id);
        long count = sheetDetailMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizException("该货品已被询价单引用，无法删除");
        }
        YcInquiryGoods goods = new YcInquiryGoods();
        goods.setId(id);
        goods.setIsDeleted(1);
        goodsService.updateById(goods);
        return R.ok();
    }
}
