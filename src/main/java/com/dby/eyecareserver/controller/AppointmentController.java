package com.dby.eyecareserver.controller;

import com.dby.eyecareserver.common.ApiResponse;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.AppointmentCreateRequest;
import com.dby.eyecareserver.enums.Role;
import com.dby.eyecareserver.security.RequireRole;
import com.dby.eyecareserver.security.UserContext;
import com.dby.eyecareserver.service.AppointmentService;
import com.dby.eyecareserver.vo.AppointmentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 预约接口：用户预约/查看我的预约/取消；管理员确认、完成、查看全部。
 */
@Tag(name = "04-预约管理")
@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Operation(summary = "创建预约", description = "日期须为今天或之后；同一天同一项目不能重复预约；用户ID取自令牌")
    @PostMapping
    public ApiResponse<AppointmentVO> create(@Valid @RequestBody AppointmentCreateRequest req) {
        return ApiResponse.ok("预约创建成功", appointmentService.create(UserContext.requireUserId(), req));
    }

    @Operation(summary = "我的预约（分页）")
    @GetMapping("/my")
    public ApiResponse<PageResult<AppointmentVO>> my(PageQuery query) {
        return ApiResponse.ok(appointmentService.pageMine(UserContext.requireUserId(), query));
    }

    @Operation(summary = "全部预约（管理员，分页，可按状态过滤）")
    @GetMapping
    @RequireRole(Role.ADMIN)
    public ApiResponse<PageResult<AppointmentVO>> all(PageQuery query,
                                                      @RequestParam(required = false) Integer status) {
        return ApiResponse.ok(appointmentService.pageAll(query, status));
    }

    @Operation(summary = "取消预约", description = "本人或管理员可取消；已完成/已取消的预约不可再取消")
    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Integer id) {
        appointmentService.cancel(UserContext.requireUserId(), UserContext.isAdmin(), id);
        return ApiResponse.ok("预约已取消", null);
    }

    @Operation(summary = "确认预约（管理员）", description = "待确认 → 已确认")
    @PostMapping("/{id}/confirm")
    @RequireRole(Role.ADMIN)
    public ApiResponse<Void> confirm(@PathVariable Integer id) {
        appointmentService.confirm(id);
        return ApiResponse.ok("预约已确认", null);
    }

    @Operation(summary = "完成预约（管理员）", description = "已确认 → 已完成")
    @PostMapping("/{id}/complete")
    @RequireRole(Role.ADMIN)
    public ApiResponse<Void> complete(@PathVariable Integer id) {
        appointmentService.complete(id);
        return ApiResponse.ok("预约已完成", null);
    }
}
