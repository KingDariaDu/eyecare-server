package com.dby.eyecareserver.controller;

import com.dby.eyecareserver.entity.Appointment;
import com.dby.eyecareserver.entity.Result;
import com.dby.eyecareserver.service.AppointmentService;
import java.util.List;
import java.util.Map;
import com.dby.eyecareserver.service.ResultService;
import com.dby.eyecareserver.dto.ResultDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**
 * 检测结果管理控制器
 * <p>提供检测结果与调查问卷结果创建、查询、更新接口，结果数据以JSON存储。</p>
 */
@Tag(name = "检测结果管理")
@RestController
@RequestMapping("/result")
public class ResultController {
    @Autowired
    private ResultService resultService;
    @Autowired
    private AppointmentService appointmentService;

    @Operation(summary = "创建检测结果")
    @Parameters({
        @Parameter(name = "appointmentId", description = "预约ID", required = true),
        @Parameter(name = "examId", description = "检测项目ID", required = true),
        @Parameter(name = "data", description = "检测结果数据(JSON格式)", required = true)
    })
    @PostMapping("/create")
    public ResultDto createResult(Integer appointmentId, Integer examId, String data) {
        Result result = new Result();
        result.setAppointmentId(appointmentId);
        result.setExamId(examId);
        result.setData(data);
        result.setExamTime(new Date());
        boolean success = resultService.save(result);
        return success ? ResultDto.ok().setMsg("结果创建成功").setData(result) : ResultDto.error().setMsg("结果创建失败");
    }
    @Operation(summary = "创建调查结果")
    @Parameters({
        
        @Parameter(name = "data", description = "检测结果数据(JSON格式)", required = true)
    })
    @PostMapping("/surveycreate")
    public ResultDto createSurvey(String data) {
        Result result = new Result();
        result.setData(data);
        result.setExamTime(new Date());
        boolean success = resultService.save(result);
        return success ? ResultDto.ok().setMsg("结果创建成功").setData(result) : ResultDto.error().setMsg("结果创建失败");
    }
    @Operation(summary = "查询检测结果")
    @Parameter(name = "id", description = "结果ID", required = true)
    @GetMapping("/get")
    public ResultDto getResult(Integer id) {
        Result result = resultService.getById(id);
        return result != null ? ResultDto.ok().setData(result) : ResultDto.error().setMsg("结果不存在");
    }

    @Operation(summary = "分页查询结果列表")
    @Parameters({
        @Parameter(name = "pageNum", description = "页码", required = true),
        @Parameter(name = "pageSize", description = "每页数量", required = true),
        @Parameter(name = "appointmentId", description = "预约ID查询"),
        @Parameter(name = "examId", description = "检测项目ID查询")
    })
    @GetMapping("/list")
    public ResultDto getResultList(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) Integer appointmentId,
            @RequestParam(required = false) Integer examId) {
        Page<Result> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Result> queryWrapper = new QueryWrapper<>();
        if (appointmentId != null) {
            queryWrapper.eq("appointment_id", appointmentId);
        }
        if (examId != null) {
            queryWrapper.eq("exam_id", examId);
        }
        Page<Result> resultPage = resultService.page(page, queryWrapper);
        return ResultDto.ok().setData(resultPage.getRecords());
    }

    @Operation(summary = "更新检测结果")
    @Parameters({
        @Parameter(name = "id", description = "结果ID", required = true),
        @Parameter(name = "data", description = "更新后的检测结果数据(JSON格式)")
    })
    @PostMapping("/update")
    public ResultDto updateResult(Integer id, String data) {
        Result result = resultService.getById(id);
        if (result == null) {
            return ResultDto.error().setMsg("结果不存在");
        }
        result.setData(data);
        boolean success = resultService.updateById(result);
        return success ? ResultDto.ok().setMsg("更新成功") : ResultDto.error().setMsg("更新失败");
    }

    @Operation(summary = "删除检测结果")
    @Parameter(name = "id", description = "结果ID", required = true)
    @DeleteMapping("/delete")
    public ResultDto deleteResult(Integer id) {
        boolean success = resultService.removeById(id);
        return success ? ResultDto.ok().setMsg("删除成功") : ResultDto.error().setMsg("删除失败");
    }

    /**
     * 获取某用户的视力检测历史（按检测时间排序，供趋势图）
     * @param userId 用户ID
     * @param examId 检查项目ID（默认1=裸眼视力）
     * @return 检测历史列表，data为{left_eye,right_eye}的JSON记录
     */
    @Operation(summary = "查询用户视力趋势")
    @Parameters({
        @Parameter(name = "userId", description = "用户ID", required = true),
        @Parameter(name = "examId", description = "检查项目ID(默认1)", required = false)
    })
    @GetMapping("/trend")
    public ResultDto getUserTrend(Integer userId, @RequestParam(required = false, defaultValue = "1") Integer examId) {
        if (userId == null) {
            return ResultDto.error().setMsg("userId不能为空");
        }
        // 先查该用户的所有预约id
        List<Appointment> apps = appointmentService.list(
            new QueryWrapper<Appointment>().eq("user_id", userId));
        if (apps.isEmpty()) {
            return ResultDto.ok().setData(java.util.Collections.emptyList());
        }
        List<Integer> appIds = apps.stream().map(Appointment::getId).collect(java.util.stream.Collectors.toList());
        // 再查这些预约下的检测结果
        List<Result> list = resultService.list(
            new QueryWrapper<Result>().in("appointment_id", appIds)
                .eq("exam_id", examId).orderByAsc("exam_time"));
        return ResultDto.ok().setData(list);
    }

    /**
     * 统计用户预约次数与完成情况
     * @param userId 用户ID
     */
    @Operation(summary = "用户预约统计")
    @Parameter(name = "userId", description = "用户ID", required = true)
    @GetMapping("/stats")
    public ResultDto getUserStats(Integer userId) {
        if (userId == null) {
            return ResultDto.error().setMsg("userId不能为空");
        }
        // 该用户所有预约 + 结果统计
        List<Appointment> apps = appointmentService.list(
            new QueryWrapper<Appointment>().eq("user_id", userId));
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("appointmentCount", apps.size());
        stats.put("doneCount", apps.stream().filter(a -> a.getStatus() != null && a.getStatus() == 1).count());
        stats.put("pendingCount", apps.stream().filter(a -> a.getStatus() != null && a.getStatus() == 0).count());
        return ResultDto.ok().setData(stats);
    }

}
