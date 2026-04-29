package top.yskc.inquiry.modules.base.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryGoods;

/**
 * 货品 Mapper
 */
@Mapper
public interface YcInquiryGoodsMapper extends BaseMapper<YcInquiryGoods> {
}
