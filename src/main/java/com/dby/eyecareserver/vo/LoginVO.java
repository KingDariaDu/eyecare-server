package com.dby.eyecareserver.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录结果：令牌 + 有效期 + 用户信息。
 */
@Data
@AllArgsConstructor
@Schema(description = "登录结果")
public class LoginVO {

    @Schema(description = "登录令牌，后续请求放入请求头 X-Token")
    private String token;

    @Schema(description = "有效期（秒）")
    private long expiresIn;

    @Schema(description = "用户信息")
    private UserVO user;
}
