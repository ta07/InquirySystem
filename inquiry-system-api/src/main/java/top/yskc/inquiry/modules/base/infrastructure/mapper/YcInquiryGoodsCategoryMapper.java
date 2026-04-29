package top.yskc.inquiry.modules.base.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryGoodsCategory;

/**
 * 货品分类 Mapper
 */
@Mapper
public interface YcInquiryGoodsCategoryMapper extends BaseMapper<YcInquiryGoodsCategory> {
}
