package top.yskc.inquiry.modules.system.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import top.yskc.inquiry.modules.system.domain.entity.YcSysLog;

/**
 * 系统操作日志 Service 接口
 */
public interface IYcSysLogService extends IService<YcSysLog> {

    /**
     * 分页查询日志列表
     *
     * @param page      分页参数
     * @param logType   日志类型
     * @param title     日志标题（模糊）
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 分页结果
     */
    IPage<YcSysLog> pageList(Page<YcSysLog> page, String logType, String title, String startTime, String endTime);
}
