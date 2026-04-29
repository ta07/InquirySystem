package top.yskc.inquiry.modules.inquiry.application.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.yskc.inquiry.common.BizException;
import top.yskc.inquiry.common.SecurityUtil;
import top.yskc.inquiry.modules.inquiry.application.service.IYcInquiryQuoteService;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquiryQuote;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheet;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheetCarrier;
import top.yskc.inquiry.modules.inquiry.infrastructure.mapper.YcInquiryQuoteMapper;
import top.yskc.inquiry.modules.inquiry.infrastructure.mapper.YcInquirySheetCarrierMapper;
import top.yskc.inquiry.modules.inquiry.infrastructure.mapper.YcInquirySheetMapper;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 运费报价 Service 实现
 */
@Service
public class YcInquiryQuoteServiceImpl extends ServiceImpl<YcInquiryQuoteMapper, YcInquiryQuote> implements IYcInquiryQuoteService {

    @Resource
    private YcInquirySheetMapper sheetMapper;

    @Resource
    private YcInquirySheetCarrierMapper sheetCarrierMapper;

    @Override
    public List<Map<String, Object>> getMySheets(Long carrierId) {
        if (carrierId == null) {
            return Collections.emptyList();
        }

        // 1. 查询该承运商被邀请且已确认的所有询价单ID
        LambdaQueryWrapper<YcInquirySheetCarrier> carrierWrapper = new LambdaQueryWrapper<>();
        carrierWrapper.eq(YcInquirySheetCarrier::getCarrierId, carrierId)
                .eq(YcInquirySheetCarrier::getInviteStatus, 2);
        List<YcInquirySheetCarrier> carriers = sheetCarrierMapper.selectList(carrierWrapper);
        if (carriers.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> sheetIds = carriers.stream().map(YcInquirySheetCarrier::getSheetId).collect(Collectors.toList());

        // 2. 查询这些询价单中处于"询价中"状态的记录
        LambdaQueryWrapper<YcInquirySheet> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(YcInquirySheet::getId, sheetIds)
                .eq(YcInquirySheet::getStatus, 4)
                .orderByDesc(YcInquirySheet::getCreateTime);
        List<YcInquirySheet> sheets = sheetMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (YcInquirySheet sheet : sheets) {
            Map<String, Object> map = new HashMap<>();
            map.put("sheetId", sheet.getId());
            map.put("sheetNo", sheet.getSheetNo());
            map.put("title", sheet.getTitle());
            map.put("originCity", sheet.getOriginCity());
            map.put("destCity", sheet.getDestCity());
            map.put("quoteDeadline", sheet.getQuoteDeadline());
            map.put("status", sheet.getStatus());
            map.put("totalWeight", sheet.getTotalWeight());
            map.put("totalVolume", sheet.getTotalVolume());
            map.put("carrierId", carrierId);

            // 查询是否已报价
            LambdaQueryWrapper<YcInquiryQuote> quoteWrapper = new LambdaQueryWrapper<>();
            quoteWrapper.eq(YcInquiryQuote::getSheetId, sheet.getId())
                    .eq(YcInquiryQuote::getCarrierId, carrierId)
                    .ne(YcInquiryQuote::getStatus, 3);
            long count = baseMapper.selectCount(quoteWrapper);
            map.put("hasQuoted", count > 0);
            result.add(map);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitQuote(YcInquiryQuote quote) {
        // 强制使用当前登录用户关联的承运商ID，防止参数篡改
        Long carrierId = SecurityUtil.getCurrentCarrierId();
        if (carrierId == null) {
            throw new BizException("当前用户未关联承运商，无法报价");
        }
        quote.setCarrierId(carrierId);

        YcInquirySheet sheet = sheetMapper.selectById(quote.getSheetId());
        if (sheet == null) {
            throw new BizException("询价单不存在");
        }
        if (sheet.getStatus() != 4) {
            throw new BizException("当前询价单不在报价阶段");
        }
        if (sheet.getQuoteDeadline() != null && sheet.getQuoteDeadline().isBefore(LocalDateTime.now())) {
            throw new BizException("报价已截止");
        }

        // 自动计算总价
        quote.setTotalAmount(calculateTotalAmount(quote));
        quote.setStatus(2);
        quote.setQuoteTime(LocalDateTime.now());

        // 检查是否已存在报价
        LambdaQueryWrapper<YcInquiryQuote> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(YcInquiryQuote::getSheetId, quote.getSheetId())
                .eq(YcInquiryQuote::getCarrierId, quote.getCarrierId());
        YcInquiryQuote exist = baseMapper.selectOne(wrapper);
        if (exist != null) {
            quote.setId(exist.getId());
            baseMapper.updateById(quote);
        } else {
            baseMapper.insert(quote);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdraw(Long quoteId) {
        YcInquiryQuote quote = baseMapper.selectById(quoteId);
        if (quote == null) {
            throw new BizException("报价不存在");
        }
        // 校验数据归属，防止越权操作
        Long carrierId = SecurityUtil.getCurrentCarrierId();
        if (carrierId == null || !carrierId.equals(quote.getCarrierId())) {
            throw new BizException("无权操作该报价");
        }
        if (quote.getStatus() != 2) {
            throw new BizException("当前状态不允许撤回");
        }
        quote.setStatus(3);
        baseMapper.updateById(quote);
    }

    private BigDecimal calculateTotalAmount(YcInquiryQuote quote) {
        BigDecimal total = BigDecimal.ZERO;
        total = total.add(quote.getBaseFreight() != null ? quote.getBaseFreight() : BigDecimal.ZERO);
        total = total.add(quote.getFuelSurcharge() != null ? quote.getFuelSurcharge() : BigDecimal.ZERO);
        total = total.add(quote.getInsuranceFee() != null ? quote.getInsuranceFee() : BigDecimal.ZERO);
        total = total.add(quote.getDeliveryFee() != null ? quote.getDeliveryFee() : BigDecimal.ZERO);
        total = total.add(quote.getTempControlFee() != null ? quote.getTempControlFee() : BigDecimal.ZERO);
        total = total.add(quote.getFragileFee() != null ? quote.getFragileFee() : BigDecimal.ZERO);
        total = total.add(quote.getRemoteFee() != null ? quote.getRemoteFee() : BigDecimal.ZERO);
        total = total.add(quote.getOtherFee() != null ? quote.getOtherFee() : BigDecimal.ZERO);
        return total;
    }
}
