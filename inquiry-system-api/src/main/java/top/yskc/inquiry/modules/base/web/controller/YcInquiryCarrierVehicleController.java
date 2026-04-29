package top.yskc.inquiry.modules.base.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryCarrierVehicleService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrierVehicle;

import javax.validation.Valid;
import java.util.List;

/**
 * 承运商车辆档案 Controller
 */
@RestController
@RequestMapping("/v1/base/carrier-vehicles")
@AllArgsConstructor
@Api(value = "承运商车辆", tags = "承运商车辆接口")
public class YcInquiryCarrierVehicleController {

    private final IYcInquiryCarrierVehicleService vehicleService;

    @GetMapping("/list")
    @ApiOperation("车辆列表")
    @SaCheckPermission("base:carrier:vehicle:list")
    public R<List<YcInquiryCarrierVehicle>> list(@RequestParam Long carrierId) {
        LambdaQueryWrapper<YcInquiryCarrierVehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(YcInquiryCarrierVehicle::getCarrierId, carrierId);
        return R.ok(vehicleService.list(wrapper));
    }

    @PostMapping("/create")
    @ApiOperation("新增车辆")
    @SaCheckPermission("base:carrier:vehicle:create")
    public R<?> create(@Valid @RequestBody YcInquiryCarrierVehicle vehicle) {
        vehicleService.save(vehicle);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("编辑车辆")
    @SaCheckPermission("base:carrier:vehicle:update")
    public R<?> update(@Valid @RequestBody YcInquiryCarrierVehicle vehicle) {
        vehicleService.updateById(vehicle);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除车辆")
    @SaCheckPermission("base:carrier:vehicle:delete")
    public R<?> delete(@PathVariable Long id) {
        vehicleService.removeById(id);
        return R.ok();
    }
}
