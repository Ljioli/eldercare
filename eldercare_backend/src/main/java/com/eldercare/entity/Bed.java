package com.eldercare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 床位实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bed")
public class Bed extends BaseEntity {

    /** 所属房间ID */
    private Long roomId;

    /** 床位号 */
    private String bedNo;

    /** 状态：0-空闲 1-已入住 2-维修中 */
    private Integer status;

    /** 当前入住老人ID（空闲为NULL） */
    private Long elderId;
}
