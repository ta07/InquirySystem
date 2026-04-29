package top.yskc.inquiry.modules.order.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.order.domain.entity.YcInquiryTransportOrderDetail;

/**
 * 运输订单明细 Mapper
 */
@Mapper
public interface YcInquiryTransportOrderDetailMapper extends BaseMapper<YcInquiryTransportOrderDetail> {
}
