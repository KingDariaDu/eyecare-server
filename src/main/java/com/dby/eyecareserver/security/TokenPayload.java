package com.dby.eyecareserver.security;

/**
 * 解析后的登录令牌载荷。
 *
 * @param userId   用户ID
 * @param username 用户名
 * @param role     角色（USER / ADMIN）
 * @param expiresAt 过期时间（epoch 秒）
 */
public record TokenPayload(Integer userId, String username, String role, long expiresAt) {
}
