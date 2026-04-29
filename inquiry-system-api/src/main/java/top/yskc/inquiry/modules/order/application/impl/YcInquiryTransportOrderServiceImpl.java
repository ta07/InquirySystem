package top.yskc.inquiry.modules.order.application.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import top.yskc.inquiry.modules.order.application.service.IYcInquiryTransportOrderService;
import top.yskc.inquiry.modules.order.domain.entity.YcInquiryTransportOrder;
import top.yskc.inquiry.modules.order.infrastructure.mapper.YcInquiryTransportOrderMapper;

/**
 * 运输订单 Service 实现
 */
@Service
public class YcInquiryTransportOrderServiceImpl extends ServiceImpl<YcInquiryTransportOrderMapper, YcInquiryTransportOrder> implements IYcInquiryTransportOrderService {

    @Override
    public IPage<YcInquiryTransportOrder> pageList(Page<YcInquiryTransportOrder> page, String keyword, Integer status) {
        LambdaQueryWrapper<YcInquiryTransportOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(YcInquiryTransportOrder::getOrderNo, keyword));
        }
        if (status != null) {
            wrapper.eq(YcInquiryTransportOrder::getStatus, status);
        }
        wrapper.orderByDesc(YcInquiryTransportOrder::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }
}
