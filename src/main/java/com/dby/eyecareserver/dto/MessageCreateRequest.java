package com.dby.eyecareserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 提交留言入参 */
@Data
@Schema(description = "提交留言请求")
public class MessageCreateRequest {

    @Schema(description = "留言内容，10~500 字")
    @NotBlank(message = "留言内容不能为空")
    @Size(min = 2, max = 500, message = "留言内容需在 2~500 字之间")
    private String content;
}
