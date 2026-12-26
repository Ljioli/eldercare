package com.eldercare.vo;

import lombok.Data;

import java.time.LocalDate;

/**
 * 老人档案详情 VO（含身份证号，仅管理员详情接口返回）
 */
@Data
public class ElderDetailVO {

    private Long id;
    private String name;
    private Integer gender;
    private String genderName;
    private Integer age;
    private String idCard;
    private String phone;
    private LocalDate birthDate;
    private String medicalHistory;
    private String allergy;
    private String dietTaboo;
    private String emergencyContact;
    private String emergencyPhone;
    private Integer healthLevel;
    private String healthLevelName;
    private Integer careLevel;
    private String careLevelName;
    private Integer status;
    private String statusName;
}
