package com.dby.eyecareserver.security;

import com.dby.eyecareserver.enums.Role;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口角色要求。标注在 controller 类或方法上，由 AuthInterceptor 校验。
 * 默认所有接口都要求登录；标了 @RequireRole(Role.ADMIN) 的接口仅管理员可访问。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    Role value() default Role.USER;
}
