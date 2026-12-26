package com.eldercare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 老人信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("elder")
public class Elder extends BaseEntity {

    /** 老人姓名 */
    private String name;

    /** 性别：1-男 2-女 */
    private Integer gender;

    /** 年龄 */
    private Integer age;

    /** 身份证号（敏感字段，仅详情返回） */
    private String idCard;

    /** 联系电话 */
    private String phone;

    /** 出生日期 */
    private LocalDate birthDate;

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

    /** 健康等级：1-自理 2-半自理 3-不能自理 */
    private Integer healthLevel;

    /** 护理等级：1-一级护理 2-二级护理 3-三级护理 4-特级护理 */
    private Integer careLevel;

    /** 状态：0-待入住 1-在住 2-外出 3-退住 */
    private Integer status;
}
