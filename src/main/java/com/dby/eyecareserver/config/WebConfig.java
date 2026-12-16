package com.dby.eyecareserver.config;

import com.dby.eyecareserver.security.AuthInterceptor;
import com.dby.eyecareserver.security.TokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：跨域 + 登录鉴权拦截器。
 * <p>
 * 白名单只放行：登录、注册、重置密码、接口文档、健康检查。
 * 其余全部需要登录；管理员接口由 @RequireRole(ADMIN) 二次校验。
 * </p>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TokenService tokenService;
    private final ObjectMapper objectMapper;

    public WebConfig(TokenService tokenService, ObjectMapper objectMapper) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("X-Token")
                .maxAge(3600);
    }

    /** 管理后台入口：/admin 与 /admin/ 统一跳转到 SPA 首页（hash 路由，无需服务端回退） */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/admin", "/admin/index.html");
        registry.addRedirectViewController("/admin/", "/admin/index.html");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor(tokenService, objectMapper))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/v1/auth/login",
                        "/api/v1/auth/register",
                        "/api/v1/auth/reset-password",
                        "/doc.html",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/swagger-resources/**",
                        "/v3/api-docs/**",
                        "/webjars/**",
                        "/favicon.ico",
                        "/error",
                        "/admin",
                        "/admin/**"
                );
    }
}
