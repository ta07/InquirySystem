package top.yskc.inquiry.modules.inquiry.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquiryQuote;

/**
 * 运费报价 Mapper
 */
@Mapper
public interface YcInquiryQuoteMapper extends BaseMapper<YcInquiryQuote> {
}
