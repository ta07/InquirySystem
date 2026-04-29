package top.yskc.inquiry.modules.system.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.BizException;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.common.SecurityUtil;
import top.yskc.inquiry.common.annotation.OperationLog;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryUserService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryUser;
import top.yskc.inquiry.modules.system.infrastructure.mapper.YcInquiryUserMapper;

import java.util.List;

/**
 * 用户管理 Controller
 */
@RestController
@RequestMapping("/v1/system/user")
@AllArgsConstructor
@Api(value = "用户管理", tags = "用户管理接口")
public class YcInquiryUserController {

    private final IYcInquiryUserService userService;
    private final YcInquiryUserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/list")
    @ApiOperation("用户列表")
    @SaCheckPermission("system:user:list")
    public R<?> list(@RequestParam(defaultValue = "1") Integer current,
                     @RequestParam(defaultValue = "10") Integer size,
                     @RequestParam(required = false) String keyword) {
        IPage<YcInquiryUser> page = userService.pageList(new Page<>(current, size), keyword);
        for (YcInquiryUser user : page.getRecords()) {
            List<String> roleNames = userMapper.selectRoleNamesByUserId(user.getId());
            if (roleNames != null && !roleNames.isEmpty()) {
                user.setRoleNames(String.join(", ", roleNames));
            }
        }
        return R.ok(page);
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("用户详情")
    @SaCheckPermission("system:user:list")
    public R<YcInquiryUser> detail(@PathVariable Long id) {
        YcInquiryUser user = userService.getById(id);
        if (user != null) {
            List<Long> roleIds = userService.getRoleIds(id);
            user.setRoleIds(roleIds);
            List<String> roleNames = userMapper.selectRoleNamesByUserId(id);
            if (roleNames != null && !roleNames.isEmpty()) {
                user.setRoleNames(String.join(", ", roleNames));
            }
        }
        return R.ok(user);
    }

    @PostMapping("/create")
    @ApiOperation("新增用户")
    @SaCheckPermission("system:user:create")
    @OperationLog(value = "新增用户", type = "system")
    public R<?> create(@RequestBody YcInquiryUser user) {
        // 校验手机号是否已存在
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            YcInquiryUser exist = userService.getByPhone(user.getPhone());
            if (exist != null) {
                throw new BizException("手机号码已存在，不可重复创建");
            }
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userService.saveUserWithRoles(user);
        return R.ok();
    }

    @PostMapping("/update")
    @ApiOperation("编辑用户")
    @SaCheckPermission("system:user:update")
    @OperationLog(value = "编辑用户", type = "system")
    public R<?> update(@RequestBody YcInquiryUser user) {
        // 禁止将管理员用户停用
        if (user.getStatus() != null && user.getStatus() == 0) {
            List<String> roleCodes = userService.getRoleCodes(user.getId());
            if (roleCodes.contains("super_admin")) {
                throw new BizException("系统管理员不可被停用");
            }
        }
        // 校验手机号唯一性（排除自身）
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            YcInquiryUser exist = userService.getByPhone(user.getPhone());
            if (exist != null && !exist.getId().equals(user.getId())) {
                throw new BizException("手机号码已被其他用户使用");
            }
        }
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        userService.updateUserWithRoles(user);
        return R.ok();
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除用户")
    @SaCheckPermission("system:user:delete")
    @OperationLog(value = "删除用户", type = "system")
    public R<?> delete(@PathVariable Long id) {
        // 禁止删除管理员用户
        List<String> roleCodes = userService.getRoleCodes(id);
        if (roleCodes.contains("super_admin")) {
            throw new BizException("系统管理员不可被删除");
        }
        // 逻辑删除，不物理删除
        YcInquiryUser user = new YcInquiryUser();
        user.setId(id);
        user.setIsDeleted(1);
        userService.updateById(user);
        return R.ok();
    }

    @PostMapping("/toggle-status/{id}")
    @ApiOperation("切换用户状态（停用/启用）")
    @SaCheckPermission("system:user:update")
    @OperationLog(value = "切换用户状态", type = "system")
    public R<?> toggleStatus(@PathVariable Long id) {
        YcInquiryUser user = userService.getById(id);
        if (user == null || user.getIsDeleted() == 1) {
            throw new BizException("用户不存在或已被删除");
        }
        // 禁止停用管理员用户
        List<String> roleCodes = userService.getRoleCodes(id);
        if (roleCodes.contains("super_admin") && user.getStatus() == 1) {
            throw new BizException("系统管理员不可被停用");
        }
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        userService.updateById(user);
        return R.ok();
    }

    @PostMapping("/recover/{id}")
    @ApiOperation("恢复已删除用户")
    @SaCheckPermission("system:user:update")
    @OperationLog(value = "恢复用户", type = "system")
    public R<?> recover(@PathVariable Long id) {
        YcInquiryUser user = userService.getById(id);
        if (user == null || user.getIsDeleted() == 0) {
            throw new BizException("用户不存在或无需恢复");
        }
        YcInquiryUser update = new YcInquiryUser();
        update.setId(id);
        update.setIsDeleted(0);
        userService.updateById(update);
        return R.ok();
    }
}
