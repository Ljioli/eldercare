package com.eldercare.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理员编辑老人档案 DTO
 */
@Data
public class ElderUpdateDTO {

    /** 老人姓名 */
    @NotBlank(message = "老人姓名不能为空")
    private String name;

    /** 性别：1-男 2-女 */
    private Integer gender;

    /** 年龄 */
    private Integer age;

    /** 身份证号 */
    private String idCard;

    /** 联系电话 */
    private String phone;

    /** 出生日期 */
    private java.time.LocalDate birthDate;

    /** 既往病史 */
    private String medicalHistory;

    /** 过敏史 */
    private String allergy;

    /** 饮食禁忌 */
    private String dietTaboo;

    /** 紧急联系人 */
    private String emergencyContact;

    /** 紧急联系电话 */
    private String emergencyPhone;

    /** 健康等级 */
    private Integer healthLevel;

    /** 护理等级 */
    private Integer careLevel;
}
