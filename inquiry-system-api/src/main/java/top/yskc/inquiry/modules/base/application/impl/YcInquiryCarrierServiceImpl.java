package top.yskc.inquiry.modules.base.application.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryCarrierService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrier;
import top.yskc.inquiry.modules.base.infrastructure.mapper.YcInquiryCarrierMapper;

/**
 * 承运商 Service 实现
 */
@Service
public class YcInquiryCarrierServiceImpl extends ServiceImpl<YcInquiryCarrierMapper, YcInquiryCarrier> implements IYcInquiryCarrierService {

    @Override
    public IPage<YcInquiryCarrier> pageList(Page<YcInquiryCarrier> page, String keyword, Integer carrierType, Integer cooperationStatus, String rating) {
        LambdaQueryWrapper<YcInquiryCarrier> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(YcInquiryCarrier::getCarrierCode, keyword)
                    .or()
                    .like(YcInquiryCarrier::getCarrierName, keyword));
        }
        if (carrierType != null) {
            wrapper.eq(YcInquiryCarrier::getCarrierType, carrierType);
        }
        if (cooperationStatus != null) {
            wrapper.eq(YcInquiryCarrier::getCooperationStatus, cooperationStatus);
        }
        if (StringUtils.hasText(rating)) {
            wrapper.eq(YcInquiryCarrier::getRating, rating);
        }
        wrapper.orderByDesc(YcInquiryCarrier::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }
}
