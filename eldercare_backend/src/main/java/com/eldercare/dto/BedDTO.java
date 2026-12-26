package com.eldercare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员新增床位 DTO
 */
@Data
public class BedDTO {

    /** 所属房间ID */
    @NotNull(message = "所属房间不能为空")
    private Long roomId;

    /** 床位号 */
    @NotBlank(message = "床位号不能为空")
    private String bedNo;
}
