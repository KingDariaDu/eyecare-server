package com.dby.eyecareserver.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 统一响应体。
 * <p>
 * 约定：{@code code == 0} 表示成功；其余为业务错误码（见 {@link ErrorCode}），
 * {@code success} 为兼容前端的布尔值（等价于 code == 0）。
 * </p>
 */
@Data
@Schema(description = "统一响应体")
public class ApiResponse<T> {

    @Schema(description = "业务码：0 成功，400 参数错误，401 未登录，403 无权限，404 不存在，409 冲突，500 系统异常")
    private int code;

    @Schema(description = "提示信息")
    private String msg;

    @Schema(description = "是否成功")
    private boolean success;

    @Schema(description = "业务数据")
    private T data;

    @Schema(description = "服务端时间戳（毫秒）")
    private long timestamp = System.currentTimeMillis();

    private ApiResponse() {
    }

    public static <T> ApiResponse<T> ok(T data) {
        return ok("执行成功", data);
    }

    public static <T> ApiResponse<T> ok() {
        return ok("执行成功", null);
    }

    public static <T> ApiResponse<T> ok(String msg, T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.code = ErrorCode.SUCCESS.getCode();
        r.msg = msg;
        r.success = true;
        r.data = data;
        return r;
    }

    public static <T> ApiResponse<T> fail(int code, String msg) {
        ApiResponse<T> r = new ApiResponse<>();
        r.code = code;
        r.msg = msg;
        r.success = false;
        return r;
    }

    public static <T> ApiResponse<T> fail(ErrorCode errorCode, String msg) {
        return fail(errorCode.getCode(), msg);
    }
}
