package top.yskc.inquiry.modules.system.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.modules.system.application.service.IYcSysLogService;
import top.yskc.inquiry.modules.system.domain.entity.YcSysLog;

/**
 * 系统操作日志 Controller
 */
@RestController
@RequestMapping("/v1/system/log")
@AllArgsConstructor
@Api(value = "操作日志", tags = "系统操作日志接口")
public class YcSysLogController {

    private final IYcSysLogService logService;

    @GetMapping("/list")
    @ApiOperation("日志列表")
    @SaCheckPermission("system:log:list")
    public R<?> list(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String logType,
                     @RequestParam(required = false) String title,
                     @RequestParam(required = false) String startTime,
                     @RequestParam(required = false) String endTime) {
        return R.ok(logService.pageList(new Page<>(current, size), logType, title, startTime, endTime));
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("日志详情")
    @SaCheckPermission("system:log:list")
    public R<YcSysLog> detail(@PathVariable Long id) {
        return R.ok(logService.getById(id));
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除日志")
    @SaCheckPermission("system:log:delete")
    public R<?> delete(@PathVariable Long id) {
        YcSysLog log = new YcSysLog();
        log.setId(id);
        log.setIsDeleted(1);
        logService.updateById(log);
        return R.ok();
    }

    @PostMapping("/clear")
    @ApiOperation("清空日志")
    @SaCheckPermission("system:log:clear")
    public R<?> clear() {
        logService.remove(null);
        return R.ok();
    }
}
