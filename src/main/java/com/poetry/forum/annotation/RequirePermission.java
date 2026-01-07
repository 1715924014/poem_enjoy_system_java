package com.poetry.forum.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限验证注解
 * 用于标注需要特定权限才能访问的接口
 *
 * @author Poetry Forum Team
 * @since 2025-12-31
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {

    /**
     * 需要的角色
     * 支持多个角色,满足任一即可
     */
    String[] value() default {};

    /**
     * 权限描述
     */
    String description() default "";
}
