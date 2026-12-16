package com.dby.eyecareserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 提交调查问卷入参 */
@Data
@Schema(description = "提交问卷请求")
public class SurveySubmitRequest {

    @Schema(description = "每日电子设备使用时长（小时，0~24）", example = "4.5")
    @NotNull(message = "请填写每日设备使用时长")
    @DecimalMin(value = "0", message = "使用时长不能为负")
    @DecimalMax(value = "24", message = "使用时长不能超过 24 小时")
    private Double deviceHours;

    @Schema(description = "是否戴眼镜：0否 1是", example = "0")
    @NotNull(message = "请选择是否戴眼镜")
    @Min(value = 0, message = "取值只能是 0 或 1")
    @Max(value = 1, message = "取值只能是 0 或 1")
    private Integer wearGlasses;

    @Schema(description = "是否定期检查视力：0否 1是", example = "1")
    @NotNull(message = "请选择是否定期检查视力")
    @Min(value = 0, message = "取值只能是 0 或 1")
    @Max(value = 1, message = "取值只能是 0 或 1")
    private Integer regularCheck;

    @Schema(description = "是否经常熬夜使用电子设备：0否 1是", example = "0")
    @NotNull(message = "请选择是否熬夜使用设备")
    @Min(value = 0, message = "取值只能是 0 或 1")
    @Max(value = 1, message = "取值只能是 0 或 1")
    private Integer lateNight;

    @Schema(description = "补充说明（选填）")
    @Size(max = 200, message = "补充说明过长")
    private String remark;
}
