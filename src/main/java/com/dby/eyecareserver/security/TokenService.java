package com.dby.eyecareserver.security;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import com.dby.eyecareserver.common.BusinessException;
import com.dby.eyecareserver.common.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录令牌服务。
 * <p>
 * 使用 HS256 签名的标准 JWT（hutool-jwt，无额外依赖），载荷包含 uid / username / role / exp。
 * 相比一期的"内存 Map"方案：无状态、重启不失效、带过期时间、可校验篡改。
 * 登出通过内存吊销表实现（单机有效；集群可换 Redis）。
 * </p>
 */
@Service
public class TokenService {

    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    private final byte[] key;
    private final long expireSeconds;

    /** 已登出的令牌：token -> 过期时间（秒），到期后自动清理 */
    private final Map<String, Long> revoked = new ConcurrentHashMap<>();

    public TokenService(@Value("${app.security.token-secret:eyecare-change-me-in-prod}") String secret,
                        @Value("${app.security.token-expire-hours:168}") long expireHours) {
        this.key = secret.getBytes(StandardCharsets.UTF_8);
        this.expireSeconds = expireHours * 3600L;
    }

    /**
     * 签发令牌。
     */
    public String issue(Integer userId, String username, String role) {
        long now = System.currentTimeMillis() / 1000;
        long exp = now + expireSeconds;
        JWT jwt = JWT.create()
                .setPayload("uid", userId)
                .setPayload("username", username)
                .setPayload("role", role)
                .setPayload("iat", now)
                .setPayload("exp", exp)
                .setKey(key);
        return jwt.sign();
    }

    /**
     * 解析并校验令牌（签名 + 过期 + 是否已登出）。校验失败返回 null，不抛异常。
     */
    public TokenPayload parse(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            JWT jwt = JWTUtil.parseToken(token.trim());
            jwt.setKey(key);
            if (!jwt.verify()) return null;
            Object uid = jwt.getPayload("uid");
            Object exp = jwt.getPayload("exp");
            if (uid == null || exp == null) return null;
            long expiresAt = ((Number) exp).longValue();
            if (System.currentTimeMillis() / 1000 > expiresAt) return null;
            if (revoked.getOrDefault(token.trim(), 0L) > System.currentTimeMillis() / 1000) return null;
            String username = String.valueOf(jwt.getPayload("username"));
            String role = String.valueOf(jwt.getPayload("role"));
            return new TokenPayload(((Number) uid).intValue(), username, role, expiresAt);
        } catch (Exception e) {
            log.debug("令牌校验失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 吊销令牌（登出）。
     */
    public void revoke(String token) {
        if (token == null || token.isBlank()) return;
        TokenPayload p = parse(token);
        if (p != null) {
            revoked.put(token.trim(), p.expiresAt());
            // 惰性清理已过期的吊销记录
            long now = System.currentTimeMillis() / 1000;
            revoked.entrySet().removeIf(e -> e.getValue() < now);
        }
    }

    public long getExpireSeconds() {
        return expireSeconds;
    }
}
