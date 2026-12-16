package com.dby.eyecareserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/** 录入检测结果入参 */
@Data
@Schema(description = "录入检测结果请求")
public class ResultCreateRequest {

    @Schema(description = "预约ID（必须是当前用户的有效预约）", example = "23")
    @NotNull(message = "请选择预约")
    private Integer appointmentId;

    @Schema(description = "检查项目ID（须与预约的项目一致）", example = "1")
    @NotNull(message = "请选择检查项目")
    private Integer examId;

    @Schema(description = "左眼裸眼视力，5分制 3.0~5.3", example = "5.0")
    @NotNull(message = "请填写左眼视力")
    @DecimalMin(value = "3.0", message = "左眼视力应在 3.0~5.3 之间")
    @DecimalMax(value = "5.3", message = "左眼视力应在 3.0~5.3 之间")
    private BigDecimal leftEye;

    @Schema(description = "右眼裸眼视力，5分制 3.0~5.3", example = "4.8")
    @NotNull(message = "请填写右眼视力")
    @DecimalMin(value = "3.0", message = "右眼视力应在 3.0~5.3 之间")
    @DecimalMax(value = "5.3", message = "右眼视力应在 3.0~5.3 之间")
    private BigDecimal rightEye;

    @Schema(description = "扩展指标 JSON（选填），如 {\"axial_length\":\"24.1mm\"}")
    @Size(max = 2000, message = "扩展数据过长")
    private String data;

    @Schema(description = "备注（选填）")
    @Size(max = 200, message = "备注过长")
    private String remark;
}
