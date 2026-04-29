package top.yskc.inquiry.modules.order.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import top.yskc.inquiry.modules.order.domain.entity.YcInquiryTransportOrder;

/**
 * 运输订单 Service 接口
 */
public interface IYcInquiryTransportOrderService extends IService<YcInquiryTransportOrder> {

    /**
     * 分页查询运输订单列表
     */
    IPage<YcInquiryTransportOrder> pageList(Page<YcInquiryTransportOrder> page, String keyword, Integer status);
}
