package com.dby.eyecareserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 更新个人资料入参（只能改自己的资料，id 从令牌取） */
@Data
@Schema(description = "更新资料请求")
public class UpdateProfileRequest {

    @Schema(description = "真实姓名")
    @Size(max = 50, message = "姓名过长")
    private String name;

    @Schema(description = "性别：男/女/其他")
    @Pattern(regexp = "^(男|女|其他)$", message = "性别只能是 男/女/其他")
    private String gender;

    @Schema(description = "年龄")
    @Min(value = 1, message = "年龄不合法")
    @Max(value = 120, message = "年龄不合法")
    private Integer age;

    @Schema(description = "邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱过长")
    private String email;

    @Schema(description = "手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
