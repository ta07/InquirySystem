package top.yskc.inquiry.modules.inquiry.application.service;

import com.baomidou.mybatisplus.extension.service.IService;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquiryQuote;

import java.util.List;
import java.util.Map;

/**
 * 运费报价 Service 接口
 */
public interface IYcInquiryQuoteService extends IService<YcInquiryQuote> {

    /**
     * 承运商视角：获取被邀请的询价单列表
     */
    List<Map<String, Object>> getMySheets(Long carrierId);

    /**
     * 提交/修改报价
     */
    void submitQuote(YcInquiryQuote quote);

    /**
     * 撤回报价
     */
    void withdraw(Long quoteId);
}
