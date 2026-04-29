package top.yskc.inquiry.modules.base.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryCarrierRouteService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrierRoute;

import javax.validation.Valid;
import java.util.List;

/**
 * 承运商线路覆盖 Controller
 */
@RestController
@RequestMapping("/v1/base/carrier-routes")
@AllArgsConstructor
@Api(value = "承运商线路", tags = "承运商线路接口")
public class YcInquiryCarrierRouteController {

    private final IYcInquiryCarrierRouteService routeService;

    @GetMapping("/list")
    @ApiOperation("线路列表")
    @SaCheckPermission("base:carrier:route:list")
    public R<List<YcInquiryCarrierRoute>> list(@RequestParam Long carrierId) {
        LambdaQueryWrapper<YcInquiryCarrierRoute> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(YcInquiryCarrierRoute::getCarrierId, carrierId);
        return R.ok(routeService.list(wrapper));
    }

    @PostMapping("/create")
    @ApiOperation("新增线路")
    @SaCheckPermission("base:carrier:route:create")
    public R<?> create(@Valid @RequestBody YcInquiryCarrierRoute route) {
        routeService.save(route);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("编辑线路")
    @SaCheckPermission("base:carrier:route:update")
    public R<?> update(@Valid @RequestBody YcInquiryCarrierRoute route) {
        routeService.updateById(route);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除线路")
    @SaCheckPermission("base:carrier:route:delete")
    public R<?> delete(@PathVariable Long id) {
        routeService.removeById(id);
        return R.ok();
    }
}
