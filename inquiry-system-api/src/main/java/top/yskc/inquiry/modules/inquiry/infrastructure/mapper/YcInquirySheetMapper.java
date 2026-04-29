package top.yskc.inquiry.modules.inquiry.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheet;

/**
 * 运输询价单 Mapper
 */
@Mapper
public interface YcInquirySheetMapper extends BaseMapper<YcInquirySheet> {
}
