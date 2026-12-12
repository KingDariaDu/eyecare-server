package com.dby.eyecareserver.config;

import com.dby.eyecareserver.dto.ResultDto;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 登录鉴权拦截器
 * <p>
 * 校验请求头 X-Token 中的登录令牌, 未登录则返回 code=-401。
 * 放行白名单: /user/login, /user/register, /user/reset-password, /doc.html, /swagger-ui, /v3/api-docs, /webjars
 * </p>
 */
public class AuthInterceptor implements HandlerInterceptor {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

        String token = request.getHeader("X-Token");
        Integer userId = JwtUtil.getUserIdByToken(token);
        if (userId == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            ResultDto dto = ResultDto.error().setMsg("未登录或登录已失效").setCode(-401);
            response.getWriter().write(MAPPER.writeValueAsString(dto));
            return false;
        }
        // 将 userId 放入 request 属性, 供 controller 使用
        request.setAttribute("currentUserId", userId);
        return true;
    }
}
