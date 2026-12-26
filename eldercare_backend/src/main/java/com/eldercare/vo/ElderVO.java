package com.eldercare.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 老人档案列表 VO（不含身份证号等敏感字段）
 */
@Data
public class ElderVO {

    private Long id;
    private String name;
    private Integer gender;
    private String genderName;
    private Integer age;
    private String phone;
    private LocalDate birthDate;
    private String medicalHistory;
    private String allergy;
    private String dietTaboo;
    private String emergencyContact;
    private String emergencyPhone;
    private Integer healthLevel;
    private Integer careLevel;
    private String careLevelName;
    private Integer status;
    private String statusName;
    private LocalDateTime createTime;
}
