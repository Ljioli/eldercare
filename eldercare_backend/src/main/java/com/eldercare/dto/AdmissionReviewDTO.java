package com.eldercare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员审核入住申请 DTO
 */
@Data
public class AdmissionReviewDTO {

    /** 审核结果：1-通过 2-拒绝 */
    @NotNull(message = "审核结果不能为空")
    private Integer result;

    /** 拒绝原因（拒绝时必填） */
    private String rejectReason;
}
