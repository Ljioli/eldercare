package com.eldercare.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 床位 VO（含入住老人信息）
 */
@Data
public class BedVO {

    private Long id;
    private Long roomId;
    private String roomNo;
    private String bedNo;
    private Integer status;
    private String statusName;
    private Long elderId;
    private String elderName;
    private LocalDateTime createTime;
}
