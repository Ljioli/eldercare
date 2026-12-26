package com.eldercare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 家属-老人绑定关系实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("family_elder")
public class FamilyElder extends BaseEntity {

    /** 家属用户ID（sys_user.id） */
    private Long userId;

    /** 老人ID（elder.id） */
    private Long elderId;

    /** 关系：父子/父女/母子/母女/配偶/其他 */
    private String relation;

    /** 是否主要监护人：0-否 1-是 */
    private Integer isPrimary;
}
