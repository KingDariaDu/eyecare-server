package com.dby.eyecareserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 管理员回复留言入参 */
@Data
@Schema(description = "回复留言请求")
public class MessageReplyRequest {

    @Schema(description = "回复内容")
    @NotBlank(message = "回复内容不能为空")
    @Size(max = 500, message = "回复内容过长")
    private String reply;
}
