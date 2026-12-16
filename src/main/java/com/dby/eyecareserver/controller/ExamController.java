package com.dby.eyecareserver.controller;

import com.dby.eyecareserver.common.ApiResponse;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.ExamSaveRequest;
import com.dby.eyecareserver.enums.Role;
import com.dby.eyecareserver.security.RequireRole;
import com.dby.eyecareserver.service.ExamService;
import com.dby.eyecareserver.vo.ExamVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 检查项目接口：查询对所有登录用户开放，增删改仅管理员。
 */
@Tag(name = "03-检查项目")
@RestController
@RequestMapping("/api/v1/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @Operation(summary = "全部检查项目（预约页下拉用）")
    @GetMapping
    public ApiResponse<List<ExamVO>> listAll() {
        return ApiResponse.ok(examService.listAll());
    }

    @Operation(summary = "分页查询检查项目（管理员）")
    @GetMapping("/page")
    @RequireRole(Role.ADMIN)
    public ApiResponse<PageResult<ExamVO>> page(PageQuery query) {
        return ApiResponse.ok(examService.pageExams(query));
    }

    @Operation(summary = "新增检查项目（管理员）")
    @PostMapping
    @RequireRole(Role.ADMIN)
    public ApiResponse<ExamVO> create(@Valid @RequestBody ExamSaveRequest req) {
        return ApiResponse.ok("创建成功", examService.create(req));
    }

    @Operation(summary = "修改检查项目（管理员）")
    @PutMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ApiResponse<ExamVO> update(@PathVariable Integer id, @Valid @RequestBody ExamSaveRequest req) {
        return ApiResponse.ok("更新成功", examService.update(id, req));
    }

    @Operation(summary = "删除检查项目（管理员）", description = "会级联删除关联的预约与结果，谨慎操作")
    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        examService.delete(id);
        return ApiResponse.ok("删除成功", null);
    }
}
