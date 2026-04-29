package top.yskc.inquiry.modules.base.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrierVehicle;

/**
 * 承运商车辆 Mapper
 */
@Mapper
public interface YcInquiryCarrierVehicleMapper extends BaseMapper<YcInquiryCarrierVehicle> {
}
