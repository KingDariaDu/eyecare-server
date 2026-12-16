package com.dby.eyecareserver.controller;

import com.dby.eyecareserver.common.ApiResponse;
import com.dby.eyecareserver.enums.Role;
import com.dby.eyecareserver.security.RequireRole;
import com.dby.eyecareserver.security.UserContext;
import com.dby.eyecareserver.service.StatsService;
import com.dby.eyecareserver.vo.StatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计接口：管理端总览 + 我的个人统计。
 */
@Tag(name = "08-数据统计")
@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @Operation(summary = "平台数据总览（管理员）")
    @GetMapping("/overview")
    @RequireRole(Role.ADMIN)
    public ApiResponse<StatsVO> overview() {
        return ApiResponse.ok(statsService.overview());
    }

    @Operation(summary = "我的统计")
    @GetMapping("/mine")
    public ApiResponse<StatsVO> mine() {
        return ApiResponse.ok(statsService.mine(UserContext.requireUserId()));
    }
}
