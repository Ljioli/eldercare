package com.eldercare.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入住申请 VO
 */
@Data
public class AdmissionApplicationVO {

    private Long id;
    private Long elderId;
    private Long applicantId;
    private String applicantName;
    private String elderName;
    private Integer gender;
    private String genderName;
    private LocalDate birthDate;
    private Integer careLevel;
    private String careLevelName;
    private String dietTaboo;
    private String medicalHistory;
    private String emergencyContact;
    private String emergencyPhone;
    private LocalDate expectedDate;
    private Integer status;
    private String statusName;
    private String rejectReason;
    private String remark;
    private LocalDateTime reviewTime;
    private LocalDateTime createTime;
}
