package com.dby.eyecareserver.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/** 创建预约入参（用户ID 从令牌取，不接受前端传入） */
@Data
@Schema(description = "创建预约请求")
public class AppointmentCreateRequest {

    @Schema(description = "检查项目ID", example = "1")
    @NotNull(message = "请选择检查项目")
    private Integer examId;

    @Schema(description = "预约日期，yyyy-MM-dd，须为今天或之后", example = "2026-12-25")
    @NotNull(message = "请选择预约日期")
    @FutureOrPresent(message = "预约日期不能早于今天")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate appointmentTime;

    @Schema(description = "备注（选填）")
    @Size(max = 200, message = "备注过长")
    private String remark;
}
