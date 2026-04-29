package top.yskc.inquiry.modules.inquiry.application.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import top.yskc.inquiry.common.BizException;
import top.yskc.inquiry.modules.inquiry.application.service.IYcInquirySheetService;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheet;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheetCarrier;
import top.yskc.inquiry.modules.inquiry.domain.entity.YcInquirySheetDetail;
import top.yskc.inquiry.modules.inquiry.infrastructure.mapper.YcInquirySheetCarrierMapper;
import top.yskc.inquiry.modules.inquiry.infrastructure.mapper.YcInquirySheetDetailMapper;
import top.yskc.inquiry.modules.inquiry.infrastructure.mapper.YcInquirySheetMapper;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 运输询价单 Service 实现
 */
@Service
public class YcInquirySheetServiceImpl extends ServiceImpl<YcInquirySheetMapper, YcInquirySheet> implements IYcInquirySheetService {

    @Resource
    private YcInquirySheetDetailMapper detailMapper;

    @Resource
    private YcInquirySheetCarrierMapper sheetCarrierMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public IPage<YcInquirySheet> pageList(Page<YcInquirySheet> page, String keyword, Integer status) {
        LambdaQueryWrapper<YcInquirySheet> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(YcInquirySheet::getSheetNo, keyword)
                    .or()
                    .like(YcInquirySheet::getTitle, keyword));
        }
        if (status != null) {
            wrapper.eq(YcInquirySheet::getStatus, status);
        }
        wrapper.orderByDesc(YcInquirySheet::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public YcInquirySheet createSheet(YcInquirySheet sheet) {
        sheet.setSheetNo(generateSheetNo());
        sheet.setStatus(1);

        List<YcInquirySheetDetail> detailList = sheet.getDetailList();
        if (!CollectionUtils.isEmpty(detailList)) {
            BigDecimal totalWeight = BigDecimal.ZERO;
            BigDecimal totalVolume = BigDecimal.ZERO;
            for (YcInquirySheetDetail detail : detailList) {
                if (detail.getWeight() != null) {
                    totalWeight = totalWeight.add(detail.getWeight());
                }
                if (detail.getVolume() != null) {
                    totalVolume = totalVolume.add(detail.getVolume());
                }
            }
            sheet.setTotalWeight(totalWeight);
            sheet.setTotalVolume(totalVolume);
        }

        baseMapper.insert(sheet);

        if (!CollectionUtils.isEmpty(detailList)) {
            for (YcInquirySheetDetail detail : detailList) {
                detail.setSheetId(sheet.getId());
                detailMapper.insert(detail);
            }
        }

        // 保存邀请承运商关系（邀请询价时）
        List<Long> carrierIds = sheet.getCarrierIds();
        if (sheet.getInquiryType() != null && sheet.getInquiryType() == 1 && !CollectionUtils.isEmpty(carrierIds)) {
            for (Long carrierId : carrierIds) {
                YcInquirySheetCarrier carrier = new YcInquirySheetCarrier();
                carrier.setSheetId(sheet.getId());
                carrier.setCarrierId(carrierId);
                carrier.setInviteStatus(2);
                sheetCarrierMapper.insert(carrier);
            }
        }

        return sheet;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long sheetId, Integer approveStatus, String remark) {
        YcInquirySheet sheet = baseMapper.selectById(sheetId);
        if (sheet == null) {
            throw new BizException("询价单不存在");
        }
        if (sheet.getStatus() != 2) {
            throw new BizException("当前状态不允许审批");
        }
        if (approveStatus == 1) {
            sheet.setStatus(3);
        } else {
            sheet.setStatus(8);
        }
        sheet.setRemark(remark);
        baseMapper.updateById(sheet);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long sheetId) {
        YcInquirySheet sheet = baseMapper.selectById(sheetId);
        if (sheet == null) {
            throw new BizException("询价单不存在");
        }
        if (sheet.getStatus() != 3) {
            throw new BizException("当前状态不允许发布");
        }
        sheet.setStatus(4);
        baseMapper.updateById(sheet);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeSheet(Long sheetId) {
        YcInquirySheet sheet = baseMapper.selectById(sheetId);
        if (sheet == null) {
            throw new BizException("询价单不存在");
        }
        if (sheet.getStatus() != 4) {
            throw new BizException("当前状态不允许截止");
        }
        sheet.setStatus(5);
        baseMapper.updateById(sheet);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void abort(Long sheetId, String reason) {
        YcInquirySheet sheet = baseMapper.selectById(sheetId);
        if (sheet == null) {
            throw new BizException("询价单不存在");
        }
        if (sheet.getStatus() == 7 || sheet.getStatus() == 11) {
            throw new BizException("已终态的询价单不允许废标");
        }
        sheet.setStatus(10);
        sheet.setRemark(reason);
        baseMapper.updateById(sheet);
    }

    /**
     * 生成询价单编号：LY + yyyyMMdd + 4位序号
     * 使用 Redis 原子递增保证分布式环境下的并发安全
     */
    private String generateSheetNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "LY" + dateStr;
        String redisKey = "inquiry:sheet:seq:" + dateStr;

        Long seq = stringRedisTemplate.opsForValue().increment(redisKey);
        if (seq != null && seq == 1) {
            stringRedisTemplate.expire(redisKey, 2, TimeUnit.DAYS);
        }

        return prefix + String.format("%04d", seq != null ? seq : 1);
    }
}
