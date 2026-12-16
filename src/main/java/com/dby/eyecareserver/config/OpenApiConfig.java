package com.dby.eyecareserver.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI（knife4j）文档配置：项目信息 + X-Token 鉴权方式，便于在文档里直接调试。
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME = "X-Token";

    @Bean
    public OpenAPI eyecareOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("青少年视力调查系统 API")
                        .version("v1")
                        .description("前后端分离 · Spring Boot 3 + MyBatis-Plus + 微信小程序。"
                                + "所有受保护接口需在请求头携带 X-Token（登录接口返回）。"
                                + "HTTP 状态恒为 200，业务结果以响应体 code 判断：0 成功 / 400 参数错误 / 401 未登录 / 403 无权限 / 404 不存在 / 409 冲突 / 500 系统异常。")
                        .contact(new Contact().name("杜秉洋")))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-Token")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME));
    }
}
