package com.hanfu.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Slf4j
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    private static final String[] PUBLIC_GET_PATHS = {
            "/api/products/**",
            "/api/history/**",
            "/api/celebrity/**",
            "/api/craft/**",
            "/api/activity/page",
            "/api/activity/*",
            "/api/forum/topics/page",
            "/api/forum/topics/*",
            "/api/comments",
            "/api/comments/count",
            "/api/comments/*/replies",
            "/api/messages",
            "/api/news",
            "/api/news/*",
            "/api/category/list",
            "/api/regions/**"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器，校验规则为 StpUtil.checkLogin() 登录校验
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 指定需要登录认证的路径
            SaRouter.match("/**")
                    .notMatch(
                        "/api/auth/login", 
                        "/api/auth/register", 
                        "/error",
                        "/upload/**",
                        "/uploads/**"          // 静态资源访问目录
                    )
                    .check(r -> {
                        // 优先从Authorization请求头中获取token
                        String token = SaHolder.getRequest().getHeader("Authorization");
                        if (token != null && token.startsWith("Bearer ")) {
                            // 提取实际的token值
                            token = token.substring(7);
                            // 设置token到Sa-Token上下文
                            StpUtil.setTokenValue(token);
                        }
                        if (isPublicGetRequest()) {
                            return;
                        }
                        StpUtil.checkLogin();
                    });

            // 指定需要管理员权限的路径
            SaRouter.match("/api/admin/**", "/api/upload/**")  // 上传接口需要管理员权限
                    .check(r -> StpUtil.getSession().get("role").equals("admin"));
        })).addPathPatterns("/**");
    }

    private boolean isPublicGetRequest() {
        String method = SaHolder.getRequest().getMethod();
        String path = SaHolder.getRequest().getRequestPath();
        return "GET".equalsIgnoreCase(method) && SaRouter.isMatch(PUBLIC_GET_PATHS, path);
    }
}
