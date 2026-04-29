package top.yskc.inquiry.modules.inquiry.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquiryQuoteDetail;

/**
 * 运费报价明细 Mapper
 */
@Mapper
public interface YcInquiryQuoteDetailMapper extends BaseMapper<YcInquiryQuoteDetail> {
}
