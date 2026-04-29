package top.yskc.inquiry.modules.system.web.controller;

import cn.dev33.satoken.stp.StpUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import top.yskc.inquiry.common.R;
import top.yskc.inquiry.common.annotation.OperationLog;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryUserService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryUser;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * SSO 门户统一认证对接 Controller
 * <p>
 * 注意事项：
 * 1. 对接前需在 application.yml 中配置 inquiry.sso.* 真实参数（由运维提供）
 * 2. 本控制器提供标准回调/同步/登出通知接口，内部验签与用户信息映射逻辑需按实际门户协议实现
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/v1/sso")
@RequiredArgsConstructor
@Api(value = "SSO 门户对接", tags = "SSO 门户统一认证接口")
public class SsoController {

    private final IYcInquiryUserService userService;

    @Value("${inquiry.sso.enabled:false}")
    private Boolean ssoEnabled;

    @Value("${inquiry.sso.portal-url:}")
    private String portalUrl;

    @Value("${inquiry.sso.app-id:}")
    private String appId;

    @Value("${inquiry.sso.callback-url:}")
    private String callbackUrl;

    /**
     * SSO 登录回调
     * <p>
     * 门户认证成功后跳转至此接口，携带授权码或 ticket，
     * 本系统需校验并向门户换取用户信息，完成本地登录。
     * </p>
     */
    @GetMapping("/callback")
    @ApiOperation("SSO 登录回调（门户跳转）")
    @OperationLog(value = "SSO 登录回调", type = "login", recordParams = false)
    public void callback(@RequestParam(required = false) String code,
                         @RequestParam(required = false) String ticket,
                         @RequestParam(required = false) String state,
                         HttpServletResponse response) throws IOException {
        if (!Boolean.TRUE.equals(ssoEnabled)) {
            log.warn("[SSO] SSO 功能未启用，请检查配置 inquiry.sso.enabled");
            response.sendRedirect("/login?error=sso_not_enabled");
            return;
        }

        log.info("[SSO] 收到登录回调: code={}, ticket={}, state={}", code, ticket, state);

        // TODO: 按实际门户协议实现
        // 1. 用 code/ticket 向 portalUrl 换取 accessToken
        // 2. 用 accessToken 获取用户信息
        // 3. 根据 portalUid 查询或创建本地用户
        // 4. 执行 StpUtil.login(userId)
        // 5. 写入 Session（tenantId, username, realName, permissions 等）
        // 6. 重定向回前端首页（带 token）

        response.sendRedirect("/sso/callback?token=" + StpUtil.getTokenValue());
    }

    /**
     * 用户信息同步（门户主动推送）
     */
    @PostMapping("/user-sync")
    @ApiOperation("用户信息同步（门户推送）")
    @OperationLog(value = "SSO 用户信息同步", type = "system")
    public R<?> userSync(@RequestBody Object payload) {
        if (!Boolean.TRUE.equals(ssoEnabled)) {
            return R.fail("SSO 功能未启用");
        }

        log.info("[SSO] 收到用户信息同步: {}", payload);

        // TODO: 按实际门户协议实现
        // 1. 验签（appSecret）
        // 2. 解析用户变更数据（新增/更新/禁用/删除）
        // 3. 同步到 yc_inquiry_user 表

        return R.ok();
    }

    /**
     * 单点登出通知（门户主动推送）
     */
    @PostMapping("/logout-notify")
    @ApiOperation("单点登出通知（门户推送）")
    @OperationLog(value = "SSO 单点登出通知", type = "login", recordParams = false)
    public R<?> logoutNotify(@RequestBody Object payload) {
        if (!Boolean.TRUE.equals(ssoEnabled)) {
            return R.fail("SSO 功能未启用");
        }

        log.info("[SSO] 收到单点登出通知: {}", payload);

        // TODO: 按实际门户协议实现
        // 1. 验签
        // 2. 根据用户ID查找当前登录会话
        // 3. 调用 StpUtil.logout(userId) 踢出用户

        return R.ok();
    }

    /**
     * 获取 SSO 登录跳转地址（供前端调用）
     */
    @GetMapping("/login-url")
    @ApiOperation("获取门户登录地址")
    public R<String> getLoginUrl() {
        if (!Boolean.TRUE.equals(ssoEnabled)) {
            return R.fail("SSO 功能未启用");
        }

        // TODO: 按实际门户协议拼接授权地址
        // 示例: portalUrl + "/oauth/authorize?client_id=" + appId + "&redirect_uri=" + callbackUrl + "&response_type=code"
        String loginUrl = portalUrl + "/sso/login?appId=" + appId + "&callback=" + callbackUrl;
        return R.ok(loginUrl);
    }
}
