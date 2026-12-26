package com.eldercare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 个人中心修改请求参数（姓名、手机号）
 */
@Data
public class UpdateProfileDTO {

    @NotBlank(message = "姓名不能为空")
    private String realName;

    @Pattern(regexp = "^$|^1\\d{10}$", message = "手机号格式不正确")
    private String phone;
}
