package top.yskc.inquiry.modules.base.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrier;

/**
 * 承运商 Mapper
 */
@Mapper
public interface YcInquiryCarrierMapper extends BaseMapper<YcInquiryCarrier> {
}
