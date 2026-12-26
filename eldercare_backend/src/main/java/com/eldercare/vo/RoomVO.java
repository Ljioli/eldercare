package com.eldercare.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 房间 VO
 */
@Data
public class RoomVO {

    private Long id;
    private String roomNo;
    private Integer floor;
    private Integer roomType;
    private String roomTypeName;
    private Integer capacity;
    private BigDecimal pricePerMonth;
    private Integer status;
    private String statusName;
    private Long bedCount;
    private Long freeBedCount;
    private LocalDateTime createTime;
}
