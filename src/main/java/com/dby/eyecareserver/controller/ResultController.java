package com.dby.eyecareserver.controller;

import com.dby.eyecareserver.common.ApiResponse;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.ResultCreateRequest;
import com.dby.eyecareserver.enums.Role;
import com.dby.eyecareserver.security.RequireRole;
import com.dby.eyecareserver.security.UserContext;
import com.dby.eyecareserver.service.ResultService;
import com.dby.eyecareserver.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 检测结果接口：录入（本人/管理员）、查看我的、趋势、管理端列表、删除。
 */
@Tag(name = "05-检测结果")
@RestController
@RequestMapping("/api/v1/results")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @Operation(summary = "录入检测结果", description = "预约须为本人（或管理员代录）、项目一致且状态为已确认/已完成；视力范围 3.0~5.3；同一预约重复录入会覆盖")
    @PostMapping
    public ApiResponse<ResultVO> create(@Valid @RequestBody ResultCreateRequest req) {
        return ApiResponse.ok("检测结果已保存", resultService.create(UserContext.requireUserId(), UserContext.isAdmin(), req));
    }

    @Operation(summary = "我的检测结果（分页）")
    @GetMapping("/my")
    public ApiResponse<PageResult<ResultVO>> my(PageQuery query) {
        return ApiResponse.ok(resultService.pageMine(UserContext.requireUserId(), query));
    }

    @Operation(summary = "全部检测结果（管理员，分页）")
    @GetMapping
    @RequireRole(Role.ADMIN)
    public ApiResponse<PageResult<ResultVO>> all(PageQuery query,
                                                 @RequestParam(required = false) Integer examId) {
        return ApiResponse.ok(resultService.pageAll(query, examId));
    }

    @Operation(summary = "我的视力趋势", description = "返回当前用户指定项目（默认裸眼视力 examId=1）的历史结果，按时间正序")
    @GetMapping("/trend")
    public ApiResponse<List<ResultVO>> trend(@RequestParam(required = false, defaultValue = "1") Integer examId) {
        return ApiResponse.ok(resultService.trend(UserContext.requireUserId(), examId));
    }

    @Operation(summary = "删除检测结果", description = "管理员可删任意；普通用户仅可删自己录入的")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        resultService.delete(UserContext.requireUserId(), UserContext.isAdmin(), id);
        return ApiResponse.ok("删除成功", null);
    }
}
