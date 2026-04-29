package top.yskc.inquiry.modules.base.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryGoodsCategoryService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryGoodsCategory;

import java.util.List;

/**
 * 货品分类 Controller
 */
@RestController
@RequestMapping("/v1/base/goods-category")
@AllArgsConstructor
@Api(value = "货品分类", tags = "货品分类接口")
public class YcInquiryGoodsCategoryController {

    private final IYcInquiryGoodsCategoryService categoryService;

    @GetMapping("/list")
    @ApiOperation("分类列表")
    @SaCheckPermission("base:goods-category:list")
    public R<List<YcInquiryGoodsCategory>> list() {
        LambdaQueryWrapper<YcInquiryGoodsCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(YcInquiryGoodsCategory::getStatus, 1)
                .orderByAsc(YcInquiryGoodsCategory::getSort);
        return R.ok(categoryService.list(wrapper));
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("分类详情")
    @SaCheckPermission("base:goods-category:list")
    public R<YcInquiryGoodsCategory> detail(@PathVariable Long id) {
        return R.ok(categoryService.getById(id));
    }

    @PostMapping("/create")
    @ApiOperation("新增分类")
    @SaCheckPermission("base:goods-category:create")
    public R<?> create(@RequestBody YcInquiryGoodsCategory category) {
        categoryService.save(category);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("编辑分类")
    @SaCheckPermission("base:goods-category:update")
    public R<?> update(@RequestBody YcInquiryGoodsCategory category) {
        categoryService.updateById(category);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除分类")
    @SaCheckPermission("base:goods-category:delete")
    public R<?> delete(@PathVariable Long id) {
        YcInquiryGoodsCategory category = new YcInquiryGoodsCategory();
        category.setId(id);
        category.setIsDeleted(1);
        categoryService.updateById(category);
        return R.ok();
    }
}
