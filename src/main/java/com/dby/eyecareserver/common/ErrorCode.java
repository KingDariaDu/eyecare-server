package com.dby.eyecareserver.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 业务错误码枚举（与 HTTP 语义对齐，统一在响应体 code 字段返回）
 */
@Getter
@Schema(description = "统一错误码")
public enum ErrorCode {
    SUCCESS(0, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已失效"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "数据冲突"),
    INTERNAL_ERROR(500, "系统繁忙，请稍后重试");

    private final int code;
    private final String defaultMessage;

    ErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }
}
