package com.eldercare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 编辑用户请求参数（管理员编辑家属/护工）
 */
@Data
public class UserUpdateDTO {

    @NotBlank(message = "姓名不能为空")
    private String realName;

    @Pattern(regexp = "^$|^1\\d{10}$", message = "手机号格式不正确")
    private String phone;
}
