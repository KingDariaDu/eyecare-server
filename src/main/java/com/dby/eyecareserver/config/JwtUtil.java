package com.dby.eyecareserver.config;

import cn.hutool.core.util.IdUtil;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 轻量级登录令牌工具类 (项目级简化实现)
 * <p>
 * 说明: 生产环境应使用 JWT (jjwt) 或 Redis 会话; 本项目为毕设规模,
 * 采用"服务端生成随机token + 内存Map映射userId"的简化方案,
 * 足够满足单机小型系统的鉴权需求, 且不引入额外依赖。
 * </p>
 */
public class JwtUtil {

    /** token -> userId 的内存映射 (进程内有效) */
    private static final Map<String, Integer> TOKEN_MAP = new ConcurrentHashMap<>();

    private JwtUtil() {}

    /**
     * 为指定用户生成一个新 token
     * @param userId 用户ID
     * @return 生成的 token 字符串
     */
    public static String generateToken(Integer userId) {
        String token = IdUtil.simpleUUID();
        TOKEN_MAP.put(token, userId);
        return token;
    }

    /**
     * 校验 token 是否有效, 并返回对应的 userId
     * @param token 登录令牌
     * @return 有效则返回 userId, 无效返回 null
     */
    public static Integer getUserIdByToken(String token) {
        if (token == null || token.isEmpty()) return null;
        return TOKEN_MAP.get(token);
    }

    /** 移除 token (登出) */
    public static void removeToken(String token) {
        if (token != null) TOKEN_MAP.remove(token);
    }
}
