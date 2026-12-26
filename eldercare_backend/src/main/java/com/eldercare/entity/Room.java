package com.eldercare.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 房间实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("room")
public class Room extends BaseEntity {

    /** 房间号（唯一） */
    private String roomNo;

    /** 楼层 */
    private Integer floor;

    /** 房型：1-单人间 2-双人间 3-三人间 4-多人间 */
    private Integer roomType;

    /** 可容纳床位数 */
    private Integer capacity;

    /** 每月收费标准（元） */
    private BigDecimal pricePerMonth;

    /** 状态：0-停用 1-可用 2-已满 */
    private Integer status;
}
