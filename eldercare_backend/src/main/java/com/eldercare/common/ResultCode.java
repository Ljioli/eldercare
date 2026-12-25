package com.eldercare.common;

import lombok.Getter;

/**
 * 统一返回状态码枚举
 */
@Getter
public enum ResultCode {

    /** 成功 */
    SUCCESS(200, "操作成功"),

    /** 通用错误 */
    ERROR(500, "系统繁忙，请稍后再试"),

    /** 参数错误 */
    PARAM_ERROR(400, "参数错误"),

    /** 未认证 / 未登录 */
    UNAUTHORIZED(401, "未登录或登录已过期"),

    /** 无权限 */
    FORBIDDEN(403, "无访问权限"),

    /** 资源不存在 */
    NOT_FOUND(404, "资源不存在"),

    /** 登录失败 */
    LOGIN_FAILED(1001, "用户名或密码错误");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
