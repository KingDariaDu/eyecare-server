package com.dby.eyecareserver.controller;

import com.dby.eyecareserver.common.ApiResponse;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.SurveySubmitRequest;
import com.dby.eyecareserver.enums.Role;
import com.dby.eyecareserver.security.RequireRole;
import com.dby.eyecareserver.security.UserContext;
import com.dby.eyecareserver.service.SurveyService;
import com.dby.eyecareserver.vo.SurveyVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 视力健康问卷接口（独立表 survey，结构化字段）。
 */
@Tag(name = "06-调查问卷")
@RestController
@RequestMapping("/api/v1/surveys")
public class SurveyController {

    private final SurveyService surveyService;

    public SurveyController(SurveyService surveyService) {
        this.surveyService = surveyService;
    }

    @Operation(summary = "提交问卷")
    @PostMapping
    public ApiResponse<SurveyVO> submit(@Valid @RequestBody SurveySubmitRequest req) {
        return ApiResponse.ok("问卷提交成功", surveyService.submit(UserContext.requireUserId(), req));
    }

    @Operation(summary = "我的问卷记录")
    @GetMapping("/my")
    public ApiResponse<List<SurveyVO>> my() {
        return ApiResponse.ok(surveyService.mine(UserContext.requireUserId()));
    }

    @Operation(summary = "全部问卷（管理员，分页）")
    @GetMapping
    @RequireRole(Role.ADMIN)
    public ApiResponse<PageResult<SurveyVO>> all(PageQuery query) {
        return ApiResponse.ok(surveyService.pageAll(query));
    }
}
