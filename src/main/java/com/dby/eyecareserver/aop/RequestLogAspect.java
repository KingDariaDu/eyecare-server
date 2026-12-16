package com.dby.eyecareserver.aop;

import com.dby.eyecareserver.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 接口访问日志切面：记录 method / uri / 当前用户 / 耗时 / 结果。
 * 慢请求（>1000ms）单独以 WARN 输出，便于定位性能问题。
 */
@Aspect
@Component
public class RequestLogAspect {

    private static final Logger log = LoggerFactory.getLogger(RequestLogAspect.class);
    private static final long SLOW_THRESHOLD_MS = 1000L;

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerMethods() {
    }

    @Around("controllerMethods()")
    public Object logRequest(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String method = "-";
        String uri = "-";
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            method = request.getMethod();
            uri = request.getRequestURI();
        }
        Integer uid = UserContext.currentUserIdOrNull();
        String target = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();
        try {
            Object result = joinPoint.proceed();
            long cost = System.currentTimeMillis() - start;
            if (cost >= SLOW_THRESHOLD_MS) {
                log.warn("慢接口 {} {} -> {} uid={} 耗时 {}ms", method, uri, target, uid, cost);
            } else {
                log.info("{} {} -> {} uid={} 耗时 {}ms", method, uri, target, uid, cost);
            }
            return result;
        } catch (Throwable t) {
            long cost = System.currentTimeMillis() - start;
            log.warn("接口异常 {} {} -> {} uid={} 耗时 {}ms 原因={}", method, uri, target, uid, cost, t.getMessage());
            throw t;
        }
    }
}
