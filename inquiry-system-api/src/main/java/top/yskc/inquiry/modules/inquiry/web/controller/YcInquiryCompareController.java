package top.yskc.inquiry.modules.inquiry.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.base.application.service.IYcInquiryCarrierService;
import top.yskc.inquiry.modules.base.domain.entity.YcInquiryCarrier;
import top.yskc.inquiry.modules.inquiry.application.service.IYcInquiryQuoteService;
import top.yskc.inquiry.modules.inquiry.application.service.IYcInquirySheetService;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquiryQuote;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheet;
import top.yskc.inquiry.modules.inquiry.infrastructure.mapper.YcInquiryQuoteMapper;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 比价分析 Controller
 */
@RestController
@RequestMapping("/v1/inquiry/compare")
@AllArgsConstructor
@Api(value = "比价分析", tags = "比价分析接口")
public class YcInquiryCompareController {

    private final IYcInquirySheetService sheetService;
    private final IYcInquiryQuoteService quoteService;
    private final IYcInquiryCarrierService carrierService;

    @Resource
    private YcInquiryQuoteMapper quoteMapper;

    @GetMapping("/{sheetId}")
    @ApiOperation("比价数据")
    @SaCheckPermission("inquiry:compare:view")
    public R<?> compare(@PathVariable Long sheetId) {
        YcInquirySheet sheet = sheetService.getById(sheetId);
        if (sheet == null) {
            return R.fail("询价单不存在");
        }

        LambdaQueryWrapper<YcInquiryQuote> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(YcInquiryQuote::getSheetId, sheetId)
                .eq(YcInquiryQuote::getStatus, 2)
                .orderByAsc(YcInquiryQuote::getTotalAmount);
        List<YcInquiryQuote> quotes = quoteMapper.selectList(wrapper);

        // 批量查询承运商信息，避免N+1问题
        List<Long> carrierIds = quotes.stream().map(YcInquiryQuote::getCarrierId).distinct().collect(Collectors.toList());
        Map<Long, YcInquiryCarrier> carrierMap = carrierService.listByIds(carrierIds).stream()
                .collect(Collectors.toMap(YcInquiryCarrier::getId, c -> c));

        List<Map<String, Object>> quoteList = new ArrayList<>();
        BigDecimal lowestAmount = null;
        BigDecimal highestAmount = null;
        BigDecimal sumAmount = BigDecimal.ZERO;

        for (int i = 0; i < quotes.size(); i++) {
            YcInquiryQuote q = quotes.get(i);
            YcInquiryCarrier carrier = carrierMap.get(q.getCarrierId());

            Map<String, Object> map = new HashMap<>();
            map.put("quoteId", q.getId());
            map.put("carrierId", q.getCarrierId());
            map.put("carrierName", carrier != null ? carrier.getCarrierName() : "");
            map.put("carrierType", carrier != null ? carrier.getCarrierType() : "");
            map.put("rating", carrier != null ? carrier.getRating() : "");
            map.put("ontimeRate", carrier != null ? carrier.getOntimeRate() : null);
            map.put("totalAmount", q.getTotalAmount());
            map.put("baseFreight", q.getBaseFreight());
            map.put("fuelSurcharge", q.getFuelSurcharge());
            map.put("insuranceFee", q.getInsuranceFee());
            map.put("deliveryFee", q.getDeliveryFee());
            map.put("transitTime", q.getTransitTime());
            map.put("isLowest", i == 0);
            quoteList.add(map);

            if (lowestAmount == null || q.getTotalAmount().compareTo(lowestAmount) < 0) {
                lowestAmount = q.getTotalAmount();
            }
            if (highestAmount == null || q.getTotalAmount().compareTo(highestAmount) > 0) {
                highestAmount = q.getTotalAmount();
            }
            sumAmount = sumAmount.add(q.getTotalAmount());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("sheetId", sheetId);
        result.put("sheetNo", sheet.getSheetNo());
        result.put("title", sheet.getTitle());
        result.put("originCity", sheet.getOriginCity());
        result.put("destCity", sheet.getDestCity());
        result.put("totalWeight", sheet.getTotalWeight());
        result.put("totalVolume", sheet.getTotalVolume());
        result.put("quoteList", quoteList);

        Map<String, Object> summary = new HashMap<>();
        summary.put("lowestAmount", lowestAmount);
        summary.put("highestAmount", highestAmount);
        summary.put("avgAmount", quotes.isEmpty() ? null : sumAmount.divide(new BigDecimal(quotes.size()), 2, RoundingMode.HALF_UP));
        summary.put("quoteCount", quotes.size());
        result.put("summary", summary);

        return R.ok(result);
    }
}
