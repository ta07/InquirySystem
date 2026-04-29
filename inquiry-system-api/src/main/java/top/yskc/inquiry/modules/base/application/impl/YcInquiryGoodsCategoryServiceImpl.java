package top.yskc.inquiry.modules.base.application.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryGoodsCategoryService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryGoodsCategory;
import top.yskc.inquiry.modules.base.infrastructure.mapper.YcInquiryGoodsCategoryMapper;

/**
 * 货品分类 Service 实现
 */
@Service
public class YcInquiryGoodsCategoryServiceImpl extends ServiceImpl<YcInquiryGoodsCategoryMapper, YcInquiryGoodsCategory> implements IYcInquiryGoodsCategoryService {
}
