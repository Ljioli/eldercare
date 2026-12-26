package com.eldercare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入住申请实体（家属提交，管理员审核）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("admission_application")
public class AdmissionApplication extends BaseEntity {

    /** 申请入住的老人ID（审核通过后回填） */
    private Long elderId;

    /** 申请人家属用户ID */
    private Long applicantId;

    /** 老人姓名 */
    private String elderName;

    /** 老人性别：1-男 2-女 */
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

    /** 意向房间ID */
    private Long roomId;

    /** 意向床位ID */
    private Long bedId;

    /** 期望入住日期 */
    private LocalDate expectedDate;

    /** 状态：0-待审核 1-已通过 2-已驳回 3-已入住 */
    private Integer status;

    /** 驳回原因 */
    private String rejectReason;

    /** 备注 */
    private String remark;

    /** 审核时间 */
    private LocalDateTime reviewTime;

    /** 审核人管理员ID */
    private Long reviewerId;
}
