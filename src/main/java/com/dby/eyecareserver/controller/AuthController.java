package com.dby.eyecareserver.controller;

import com.dby.eyecareserver.common.ApiResponse;
import com.dby.eyecareserver.dto.ChangePasswordRequest;
import com.dby.eyecareserver.dto.LoginRequest;
import com.dby.eyecareserver.dto.RegisterRequest;
import com.dby.eyecareserver.dto.ResetPasswordRequest;
import com.dby.eyecareserver.dto.UpdateProfileRequest;
import com.dby.eyecareserver.entity.User;
import com.dby.eyecareserver.security.TokenPayload;
import com.dby.eyecareserver.security.TokenService;
import com.dby.eyecareserver.security.UserContext;
import com.dby.eyecareserver.service.UserService;
import com.dby.eyecareserver.vo.LoginVO;
import com.dby.eyecareserver.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 认证与个人中心接口（登录/注册/登出/我的信息/改密码）。
 */
@Tag(name = "01-认证与个人中心")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;
    private final TokenService tokenService;

    public AuthController(UserService userService, TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }

    @Operation(summary = "注册", description = "用户名唯一；密码 BCrypt 存储；注册后角色为 USER")
    @PostMapping("/register")
    public ApiResponse<UserVO> register(@Valid @RequestBody RegisterRequest req) {
        User user = userService.register(req);
        return ApiResponse.ok("注册成功", UserVO.from(user));
    }

    @Operation(summary = "登录", description = "返回 JWT 令牌（有效期见 expiresIn），后续请求头 X-Token 携带")
    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@Valid @RequestBody LoginRequest req) {
        User user = userService.authenticate(req.getUsername(), req.getPassword());
        String token = tokenService.issue(user.getId(), user.getUsername(), user.getRole());
        return ApiResponse.ok("登录成功", new LoginVO(token, tokenService.getExpireSeconds(), UserVO.from(user)));
    }

    @Operation(summary = "登出", description = "服务端吊销当前令牌")
    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String token = request.getHeader("X-Token");
        if (token == null || token.isBlank()) {
            String auth = request.getHeader("Authorization");
            if (auth != null && auth.startsWith("Bearer ")) {
                token = auth.substring(7);
            }
        }
        tokenService.revoke(token);
        return ApiResponse.ok("已登出", null);
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public ApiResponse<UserVO> me() {
        User user = userService.getOrThrow(UserContext.requireUserId());
        return ApiResponse.ok(UserVO.from(user));
    }

    @Operation(summary = "更新当前登录用户资料")
    @PutMapping("/me")
    public ApiResponse<UserVO> updateMe(@Valid @RequestBody UpdateProfileRequest req) {
        return ApiResponse.ok("更新成功", userService.updateProfile(UserContext.requireUserId(), req));
    }

    @Operation(summary = "修改密码", description = "需校验旧密码")
    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(UserContext.requireUserId(), req);
        return ApiResponse.ok("密码修改成功", null);
    }

    @Operation(summary = "重置密码", description = "凭用户名 + 注册手机号重置（无需登录）")
    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        userService.resetPassword(req);
        return ApiResponse.ok("密码重置成功", null);
    }

    @Operation(summary = "解析当前令牌信息（调试验证用）")
    @GetMapping("/whoami")
    public ApiResponse<TokenPayload> whoami() {
        UserContext.Principal p = UserContext.get();
        return ApiResponse.ok(new TokenPayload(p.id(), p.username(), p.role(), 0));
    }
}
