package com.eldercare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 家属提交入住申请 DTO
 */
@Data
public class AdmissionApplyDTO {

    /** 老人姓名 */
    @NotBlank(message = "老人姓名不能为空")
    private String elderName;

    /** 老人性别：1-男 2-女 */
    @NotNull(message = "请选择性别")
    private Integer gender;

    /** 老人出生日期 */
    private LocalDate birthDate;

    /** 护理等级 */
    private Integer careLevel;

    /** 饮食禁忌 */
    private String dietTaboo;

    /** 既往病史 */
    private String medicalHistory;

    /** 紧急联系人 */
    private String emergencyContact;

    /** 紧急联系电话 */
    private String emergencyPhone;

    /** 期望入住日期 */
    private LocalDate expectedDate;

    /** 备注 */
    private String remark;
}
