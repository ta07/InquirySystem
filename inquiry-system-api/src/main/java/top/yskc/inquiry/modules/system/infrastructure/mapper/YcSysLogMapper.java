package top.yskc.inquiry.modules.system.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import top.yskc.inquiry.modules.system.domain.entity.YcSysLog;

/**
 * 系统操作日志 Mapper
 */
@Mapper
public interface YcSysLogMapper extends BaseMapper<YcSysLog> {
}
