package top.yskc.inquiry.modules.inquiry.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheetDetail;

/**
 * 运输询价单货品明细 Mapper
 */
@Mapper
public interface YcInquirySheetDetailMapper extends BaseMapper<YcInquirySheetDetail> {
}
