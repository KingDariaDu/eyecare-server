package com.dby.eyecareserver.controller;

import com.dby.eyecareserver.common.ApiResponse;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.enums.Role;
import com.dby.eyecareserver.security.RequireRole;
import com.dby.eyecareserver.security.UserContext;
import com.dby.eyecareserver.service.UserService;
import com.dby.eyecareserver.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理接口（仅管理员）。个人资料维护请用 /api/v1/auth/me。
 */
@Tag(name = "02-用户管理(管理员)")
@RestController
@RequestMapping("/api/v1/users")
@RequireRole(Role.ADMIN)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "分页查询用户")
    @GetMapping
    public ApiResponse<PageResult<UserVO>> page(PageQuery query) {
        return ApiResponse.ok(userService.pageUsers(query));
    }

    @Operation(summary = "查询用户详情")
    @GetMapping("/{id}")
    public ApiResponse<UserVO> get(@PathVariable Integer id) {
        return ApiResponse.ok(UserVO.from(userService.getOrThrow(id)));
    }

    @Operation(summary = "删除用户", description = "级联删除其预约/结果/留言/问卷；不能删除自己和管理员")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        userService.deleteUser(UserContext.requireUserId(), id);
        return ApiResponse.ok("删除成功", null);
    }
}
