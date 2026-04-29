package top.yskc.inquiry.modules.base.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrierRoute;

/**
 * 承运商线路 Mapper
 */
@Mapper
public interface YcInquiryCarrierRouteMapper extends BaseMapper<YcInquiryCarrierRoute> {
}
