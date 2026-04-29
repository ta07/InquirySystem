package top.yskc.inquiry.modules.base.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.BizException;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryCarrierRouteService;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryCarrierService;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryCarrierVehicleService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrier;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrierRoute;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrierVehicle;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquiryQuote;
import top.yskc.inquiry.modules.inquiry.infrastructure.mapper.YcInquiryQuoteMapper;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 承运商管理 Controller
 */
@RestController
@RequestMapping("/v1/base/carrier")
@AllArgsConstructor
@Api(value = "承运商管理", tags = "承运商管理接口")
public class YcInquiryCarrierController {

    private final IYcInquiryCarrierService carrierService;
    private final IYcInquiryCarrierVehicleService vehicleService;
    private final IYcInquiryCarrierRouteService routeService;
    private final YcInquiryQuoteMapper quoteMapper;

    @GetMapping("/list")
    @ApiOperation("承运商列表")
    @SaCheckPermission("base:carrier:list")
    public R<?> list(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Integer carrierType,
                     @RequestParam(required = false) Integer cooperationStatus,
                     @RequestParam(required = false) String rating) {
        return R.ok(carrierService.pageList(new Page<>(current, size), keyword, carrierType, cooperationStatus, rating));
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("承运商详情（含车辆+线路）")
    @SaCheckPermission("base:carrier:list")
    public R<?> detail(@PathVariable Long id) {
        YcInquiryCarrier carrier = carrierService.getById(id);
        if (carrier == null) {
            return R.fail("承运商不存在");
        }

        LambdaQueryWrapper<YcInquiryCarrierVehicle> vehicleWrapper = new LambdaQueryWrapper<>();
        vehicleWrapper.eq(YcInquiryCarrierVehicle::getCarrierId, id);
        List<YcInquiryCarrierVehicle> vehicleList = vehicleService.list(vehicleWrapper);

        LambdaQueryWrapper<YcInquiryCarrierRoute> routeWrapper = new LambdaQueryWrapper<>();
        routeWrapper.eq(YcInquiryCarrierRoute::getCarrierId, id);
        List<YcInquiryCarrierRoute> routeList = routeService.list(routeWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("carrier", carrier);
        result.put("vehicleList", vehicleList);
        result.put("routeList", routeList);
        return R.ok(result);
    }

    @PostMapping("/create")
    @ApiOperation("新增承运商")
    @SaCheckPermission("base:carrier:create")
    public R<?> create(@Valid @RequestBody YcInquiryCarrier carrier) {
        carrierService.save(carrier);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("编辑承运商")
    @SaCheckPermission("base:carrier:update")
    public R<?> update(@Valid @RequestBody YcInquiryCarrier carrier) {
        carrierService.updateById(carrier);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除承运商")
    @SaCheckPermission("base:carrier:delete")
    public R<?> delete(@PathVariable Long id) {
        LambdaQueryWrapper<YcInquiryQuote> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(YcInquiryQuote::getCarrierId, id);
        long count = quoteMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizException("该承运商已有报价记录，无法删除");
        }
        YcInquiryCarrier carrier = new YcInquiryCarrier();
        carrier.setId(id);
        carrier.setIsDeleted(1);
        carrierService.updateById(carrier);
        return R.ok();
    }
}
