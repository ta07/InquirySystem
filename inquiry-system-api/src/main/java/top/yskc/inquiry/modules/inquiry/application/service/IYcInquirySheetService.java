package top.yskc.inquiry.modules.inquiry.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheet;

import java.util.Map;

/**
 * 运输询价单 Service 接口
 */
public interface IYcInquirySheetService extends IService<YcInquirySheet> {

    /**
     * 分页查询询价单列表
     */
    IPage<YcInquirySheet> pageList(Page<YcInquirySheet> page, String keyword, Integer status);

    /**
     * 创建询价单
     */
    YcInquirySheet createSheet(YcInquirySheet sheet);

    /**
     * 审批通过/驳回
     */
    void approve(Long sheetId, Integer approveStatus, String remark);

    /**
     * 发布询价
     */
    void publish(Long sheetId);

    /**
     * 截止报价
     */
    void closeSheet(Long sheetId);

    /**
     * 废标
     */
    void abort(Long sheetId, String reason);
}
