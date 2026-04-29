package top.yskc.inquiry.modules.base.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrier;

/**
 * 承运商 Service 接口
 */
public interface IYcInquiryCarrierService extends IService<YcInquiryCarrier> {

    /**
     * 分页查询承运商列表
     */
    IPage<YcInquiryCarrier> pageList(Page<YcInquiryCarrier> page, String keyword, Integer carrierType, Integer cooperationStatus, String rating);
}
