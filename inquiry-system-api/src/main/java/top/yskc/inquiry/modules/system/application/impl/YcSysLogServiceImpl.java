package top.yskc.inquiry.modules.system.application.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import top.yskc.inquiry.modules.system.application.service.IYcSysLogService;
import top.yskc.inquiry.modules.system.domain.entity.YcSysLog;
import top.yskc.inquiry.modules.system.infrastructure.mapper.YcSysLogMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 系统操作日志 Service 实现
 */
@Service
public class YcSysLogServiceImpl extends ServiceImpl<YcSysLogMapper, YcSysLog> implements IYcSysLogService {

    @Override
    public IPage<YcSysLog> pageList(Page<YcSysLog> page, String logType, String title, String startTime, String endTime) {
        LambdaQueryWrapper<YcSysLog> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(logType)) {
            wrapper.eq(YcSysLog::getLogType, logType);
        }
        if (StringUtils.hasText(title)) {
            wrapper.like(YcSysLog::getTitle, title);
        }
        if (StringUtils.hasText(startTime)) {
            wrapper.ge(YcSysLog::getCreateTime, parseTime(startTime));
        }
        if (StringUtils.hasText(endTime)) {
            wrapper.le(YcSysLog::getCreateTime, parseTime(endTime));
        }

        wrapper.orderByDesc(YcSysLog::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    private LocalDateTime parseTime(String timeStr) {
        return LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
