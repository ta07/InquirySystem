package top.yskc.inquiry.modules.order.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.order.application.service.IYcInquiryTransportOrderService;
import top.yskc.inquiry.modules.order.domain.entity.YcInquiryTransportOrder;

/**
 * 运输订单 Controller
 */
@RestController
@RequestMapping("/v1/order/manage")
@AllArgsConstructor
@Api(value = "运输订单", tags = "运输订单接口")
public class YcInquiryTransportOrderController {

    private final IYcInquiryTransportOrderService orderService;

    @GetMapping("/list")
    @ApiOperation("订单列表")
    @SaCheckPermission("order:manage:list")
    public R<?> list(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Integer status) {
        return R.ok(orderService.pageList(new Page<>(current, size), keyword, status));
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("订单详情")
    @SaCheckPermission("order:manage:list")
    public R<YcInquiryTransportOrder> detail(@PathVariable Long id) {
        return R.ok(orderService.getById(id));
    }

    @PostMapping("/create")
    @ApiOperation("创建订单")
    @SaCheckPermission("order:manage:create")
    public R<?> create(@RequestBody YcInquiryTransportOrder order) {
        orderService.save(order);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("编辑订单")
    @SaCheckPermission("order:manage:update")
    public R<?> update(@RequestBody YcInquiryTransportOrder order) {
        orderService.updateById(order);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除订单")
    @SaCheckPermission("order:manage:delete")
    public R<?> delete(@PathVariable Long id) {
        YcInquiryTransportOrder order = new YcInquiryTransportOrder();
        order.setId(id);
        order.setIsDeleted(1);
        orderService.updateById(order);
        return R.ok();
    }
}
