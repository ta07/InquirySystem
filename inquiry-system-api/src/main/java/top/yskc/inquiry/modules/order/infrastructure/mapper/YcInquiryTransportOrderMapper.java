package top.yskc.inquiry.modules.order.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.order.domain.entity.YcInquiryTransportOrder;

/**
 * 运输订单 Mapper
 */
@Mapper
public interface YcInquiryTransportOrderMapper extends BaseMapper<YcInquiryTransportOrder> {
}
