package com.eldercare.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色校验注解
 * <p>标注在 Controller 方法上，限制可访问的角色。</p>
 * <p>示例：{@code @RequireRole(RoleConstants.ADMIN)} 仅管理员可访问。</p>
 * <p>不标注时仅要求登录（任意角色）。</p>
 */
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /**
     * 允许访问的角色数组（0-管理员 1-家属 2-护工）
     */
    int[] value();
}
