package top.yskc.inquiry.modules.base.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryGoods;

/**
 * 货品 Service 接口
 */
public interface IYcInquiryGoodsService extends IService<YcInquiryGoods> {

    /**
     * 分页查询货品列表
     */
    IPage<YcInquiryGoods> pageList(Page<YcInquiryGoods> page, String keyword, Long categoryId, Integer isFragile, Integer isLiquid);
}
