package com.dby.eyecareserver.exception;

import com.dby.eyecareserver.dto.ResultDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * <p>
 * 捕获所有未处理异常, 统一返回 ResultDto(code=-1), 避免堆栈直接暴露给前端。
 * </p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResultDto handleException(Exception e) {
        log.error("全局异常: ", e);
        return ResultDto.error().setMsg("系统繁忙: " + e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResultDto handleIllegalArgument(IllegalArgumentException e) {
        return ResultDto.error().setMsg(e.getMessage());
    }
}
