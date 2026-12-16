package com.dby.eyecareserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 新增/修改检查项目入参 */
@Data
@Schema(description = "保存检查项目请求")
public class ExamSaveRequest {

    @Schema(description = "项目名称", example = "裸眼视力检查")
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 50, message = "项目名称过长")
    private String name;

    @Schema(description = "项目说明")
    @Size(max = 2000, message = "项目说明过长")
    private String description;
}
