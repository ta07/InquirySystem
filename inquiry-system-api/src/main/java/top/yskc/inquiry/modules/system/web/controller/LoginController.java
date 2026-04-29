package top.yskc.inquiry.modules.system.web.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.BizException;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.common.annotation.OperationLog;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryMenuService;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryMenu;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryUser;
import top.yskc.inquiry.modules.system.web.dto.LoginDTO;
import top.yskc.inquiry.modules.system.web.vo.LoginVO;
import top.yskc.inquiry.modules.system.web.vo.MenuVO;
import top.yskc.inquiry.modules.system.web.vo.UserInfoVO;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 登录认证 Controller
 */
@Slf4j
@RestController
@RequestMapping("/v1/auth")
@AllArgsConstructor
@Api(value = "登录认证", tags = "登录认证接口")
public class LoginController {

    private final IYcInquiryUserService userService;
    private final IYcInquiryMenuService menuService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/login")
    @ApiOperation("账号密码登录")
    @OperationLog(value = "用户登录", type = "login", recordParams = false)
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        log.info("[Login] 用户登录: username={}", dto.getUsername());

        YcInquiryUser user = userService.getByUsername(dto.getUsername());
        if (user == null) {
            throw new BizException(401, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BizException("账号已被禁用，请联系管理员");
        }

        // 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }

        // Sa-Token 登录
        StpUtil.login(user.getId());

        // 写入 Session（注意 null 检查）
        if (user.getTenantId() != null) {
            StpUtil.getSession().set("tenantId", user.getTenantId());
        }
        if (user.getUsername() != null) {
            StpUtil.getSession().set("username", user.getUsername());
        }
        if (user.getRealName() != null) {
            StpUtil.getSession().set("realName", user.getRealName());
        }
        if (user.getCarrierId() != null) {
            StpUtil.getSession().set("carrierId", user.getCarrierId());
        }

        // 获取角色和权限
        List<String> roles = userService.getRoleCodes(user.getId());
        List<String> permissions = userService.getPermissions(user.getId());

        // 缓存权限到 Sa-Token
        if (!permissions.isEmpty()) {
            StpUtil.getSession().set("permissions", permissions);
        }

        LoginVO vo = new LoginVO();
        vo.setToken(StpUtil.getTokenValue());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setRoles(roles);
        vo.setPermissions(permissions);

        log.info("[Login] 登录成功: userId={}, username={}", user.getId(), user.getUsername());
        return R.ok(vo);
    }

    @PostMapping("/logout")
    @ApiOperation("退出登录")
    @OperationLog(value = "用户退出", type = "login", recordParams = false)
    public R<?> logout() {
        Long userId = StpUtil.getLoginIdAsLong();
        StpUtil.logout();
        log.info("[Logout] 用户退出: userId={}", userId);
        return R.ok();
    }

    @GetMapping("/info")
    @ApiOperation("获取当前登录用户信息")
    public R<UserInfoVO> info() {
        Long userId = StpUtil.getLoginIdAsLong();
        YcInquiryUser user = userService.getById(userId);
        if (user == null) {
            throw new BizException(401, "用户不存在或已删除");
        }

        UserInfoVO vo = new UserInfoVO();
        BeanUtil.copyProperties(user, vo);
        vo.setRoles(userService.getRoleCodes(userId));
        vo.setPermissions(userService.getPermissions(userId));
        return R.ok(vo);
    }

    @GetMapping("/menus")
    @ApiOperation("获取当前用户菜单树")
    public R<List<MenuVO>> menus() {
        Long userId = StpUtil.getLoginIdAsLong();

        // 超级管理员返回所有菜单
        List<String> roleCodes = userService.getRoleCodes(userId);
        List<YcInquiryMenu> menus;
        if (roleCodes.contains("super_admin")) {
            LambdaQueryWrapper<YcInquiryMenu> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(YcInquiryMenu::getHidden, 0)
                   .eq(YcInquiryMenu::getStatus, 1)
                   .orderByAsc(YcInquiryMenu::getSort);
            menus = menuService.list(wrapper);
        } else {
            // 查询用户角色对应的菜单
            List<Long> roleIds = userService.getRoleIds(userId);
            menus = menuService.getMenusByRoleIds(roleIds);
        }

        List<MenuVO> voList = menus.stream().map(this::convertMenu).collect(Collectors.toList());
        return R.ok(buildMenuTree(voList));
    }

    private MenuVO convertMenu(YcInquiryMenu menu) {
        MenuVO vo = new MenuVO();
        BeanUtil.copyProperties(menu, vo);
        return vo;
    }

    private List<MenuVO> buildMenuTree(List<MenuVO> menus) {
        List<MenuVO> tree = new ArrayList<>();
        for (MenuVO menu : menus) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                tree.add(findChildren(menu, menus));
            }
        }
        tree.sort((a, b) -> {
            int sa = a.getSort() != null ? a.getSort() : 0;
            int sb = b.getSort() != null ? b.getSort() : 0;
            return Integer.compare(sa, sb);
        });
        return tree;
    }

    private MenuVO findChildren(MenuVO parent, List<MenuVO> menus) {
        List<MenuVO> children = new ArrayList<>();
        for (MenuVO menu : menus) {
            if (parent.getId().equals(menu.getParentId())) {
                children.add(findChildren(menu, menus));
            }
        }
        children.sort((a, b) -> {
            int sa = a.getSort() != null ? a.getSort() : 0;
            int sb = b.getSort() != null ? b.getSort() : 0;
            return Integer.compare(sa, sb);
        });
        parent.setChildren(children);
        return parent;
    }
}
