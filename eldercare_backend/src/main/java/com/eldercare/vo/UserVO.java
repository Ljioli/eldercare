package com.eldercare.vo;

import lombok.Data;

/**
 * 用户信息 VO（不含密码）
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String realName;

    private String phone;

    private Integer role;

    private String roleName;

    private Integer status;
}
