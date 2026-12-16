package com.dby.eyecareserver.security;

import com.dby.eyecareserver.common.ApiResponse;
import com.dby.eyecareserver.common.ErrorCode;
import com.dby.eyecareserver.enums.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 登录鉴权 + 角色校验拦截器。
 * <p>
 * 1. 从请求头 X-Token（或 Authorization: Bearer xxx）解析 JWT；
 * 2. 校验失败返回统一响应体 {code:401}（HTTP 200，业务码判断）；
 * 3. 校验通过后写入 {@link UserContext}；
 * 4. 若 handler 标注 @RequireRole(ADMIN) 而当前用户非管理员，返回 {code:403}。
 * </p>
 */
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(TokenService tokenService, ObjectMapper objectMapper) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true; // 静态资源等非 handler 请求
        }

        TokenPayload payload = tokenService.parse(resolveToken(request));
        if (payload == null) {
            write(response, ErrorCode.UNAUTHORIZED, "未登录或登录已失效");
            return false;
        }
        UserContext.set(new UserContext.Principal(payload.userId(), payload.username(), payload.role()));

        RequireRole required = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (required == null) {
            required = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (required != null && required.value() == Role.ADMIN && !Role.isAdmin(payload.role())) {
            write(response, ErrorCode.FORBIDDEN, "无权限访问，需要管理员角色");
            return false;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String token = request.getHeader("X-Token");
        if (token == null || token.isBlank()) {
            String auth = request.getHeader("Authorization");
            if (auth != null && auth.startsWith("Bearer ")) {
                token = auth.substring(7);
            }
        }
        return token;
    }

    private void write(HttpServletResponse response, ErrorCode code, String msg) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(code, msg)));
    }
}
