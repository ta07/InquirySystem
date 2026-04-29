package top.yskc.inquiry.modules.base.application.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryCarrierVehicleService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrierVehicle;
import top.yskc.inquiry.modules.base.infrastructure.mapper.YcInquiryCarrierVehicleMapper;

/**
 * 承运商车辆 Service 实现
 */
@Service
public class YcInquiryCarrierVehicleServiceImpl extends ServiceImpl<YcInquiryCarrierVehicleMapper, YcInquiryCarrierVehicle> implements IYcInquiryCarrierVehicleService {
}
