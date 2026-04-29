package top.yskc.inquiry.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 拦截器配置
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
                    // 登录校验
                    SaRouter.match("/v1/**")
                            .notMatch(
                                    // 认证相关接口
                                    "/v1/auth/login",
                                    "/v1/auth/captcha",
                                    // SSO 相关（预留）
                                    "/v1/sso/callback",
                                    "/v1/sso/user-sync",
                                    "/v1/sso/logout-notify",
                                    // 内部接口
                                    "/v1/inner/**"
                            )
                            .check(r -> StpUtil.checkLogin());
                }))
                .addPathPatterns("/v1/**")
                .excludePathPatterns(
                        // API 文档
                        "/doc.html",
                        "/webjars/**",
                        "/swagger-resources/**",
                        "/v2/api-docs/**",
                        "/favicon.ico"
                );
    }
}
