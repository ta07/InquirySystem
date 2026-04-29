package top.yskc.inquiry.modules.order.application.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import top.yskc.inquiry.modules.order.application.service.IYcInquiryBidResultService;
import top.yskc.inquiry.modules.order.domain.entity.YcInquiryBidResult;
import top.yskc.inquiry.modules.order.infrastructure.mapper.YcInquiryBidResultMapper;

/**
 * 中标结果 Service 实现
 */
@Service
public class YcInquiryBidResultServiceImpl extends ServiceImpl<YcInquiryBidResultMapper, YcInquiryBidResult> implements IYcInquiryBidResultService {
}
