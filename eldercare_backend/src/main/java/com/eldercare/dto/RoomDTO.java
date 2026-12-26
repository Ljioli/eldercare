package com.eldercare.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理员新增房间 DTO
 */
@Data
public class RoomDTO {

    /** 房间号 */
    @NotBlank(message = "房间号不能为空")
    private String roomNo;

    /** 楼层 */
    private Integer floor;

    /** 房型：1-单人间 2-双人间 3-三人间 4-多人间 */
    private Integer roomType;

    /** 可容纳床位数 */
    private Integer capacity;
}
