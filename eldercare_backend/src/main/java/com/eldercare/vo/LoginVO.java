package com.eldercare.vo;

import lombok.Data;

/**
 * 登录结果 VO（token + 用户信息，不含密码）
 */
@Data
public class LoginVO {

    /** JWT token */
    private String token;

    /** 用户ID */
    private Long id;

    /** 账号 */
    private String username;

    /** 姓名 */
    private String realName;

    /** 角色：0-管理员 1-家属 2-护工 */
    private Integer role;

    /** 角色名称 */
    private String roleName;
}
