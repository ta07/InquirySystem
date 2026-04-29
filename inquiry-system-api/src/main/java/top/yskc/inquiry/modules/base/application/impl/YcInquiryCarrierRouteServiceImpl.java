package top.yskc.inquiry.modules.base.application.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryCarrierRouteService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrierRoute;
import top.yskc.inquiry.modules.base.infrastructure.mapper.YcInquiryCarrierRouteMapper;

/**
 * 承运商线路 Service 实现
 */
@Service
public class YcInquiryCarrierRouteServiceImpl extends ServiceImpl<YcInquiryCarrierRouteMapper, YcInquiryCarrierRoute> implements IYcInquiryCarrierRouteService {
}
