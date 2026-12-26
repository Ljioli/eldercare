package com.eldercare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 护工-老人照护分配实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("caregiver_assignment")
public class CaregiverAssignment extends BaseEntity {

    /** 护工用户ID（sys_user.id） */
    private Long caregiverId;

    /** 老人ID（elder.id） */
    private Long elderId;

    /** 分配日期 */
    private LocalDate assignDate;

    /** 状态：0-已解除 1-照护中 */
    private Integer status;
}
