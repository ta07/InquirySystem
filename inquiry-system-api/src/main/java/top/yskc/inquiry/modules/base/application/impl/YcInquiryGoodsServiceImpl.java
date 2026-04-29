package top.yskc.inquiry.modules.base.application.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryGoodsService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryGoods;
import top.yskc.inquiry.modules.base.infrastructure.mapper.YcInquiryGoodsMapper;

/**
 * 货品 Service 实现
 */
@Service
public class YcInquiryGoodsServiceImpl extends ServiceImpl<YcInquiryGoodsMapper, YcInquiryGoods> implements IYcInquiryGoodsService {

    @Override
    public IPage<YcInquiryGoods> pageList(Page<YcInquiryGoods> page, String keyword, Long categoryId, Integer isFragile, Integer isLiquid) {
        LambdaQueryWrapper<YcInquiryGoods> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(YcInquiryGoods::getGoodsCode, keyword)
                    .or()
                    .like(YcInquiryGoods::getGoodsName, keyword)
                    .or()
                    .like(YcInquiryGoods::getBrand, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(YcInquiryGoods::getCategoryId, categoryId);
        }
        if (isFragile != null) {
            wrapper.eq(YcInquiryGoods::getIsFragile, isFragile);
        }
        if (isLiquid != null) {
            wrapper.eq(YcInquiryGoods::getIsLiquid, isLiquid);
        }
        wrapper.orderByDesc(YcInquiryGoods::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }
}
