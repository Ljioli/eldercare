package com.eldercare.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eldercare.dto.AdmissionApplyDTO;
import com.eldercare.dto.AdmissionReviewDTO;
import com.eldercare.vo.AdmissionApplicationVO;

/**
 * 入住申请服务
 */
public interface AdmissionService {

    /**
     * 家属提交入住申请
     */
    void apply(AdmissionApplyDTO dto);

    /**
     * 家属查看自己的申请列表（分页，按状态筛选）
     */
    Page<AdmissionApplicationVO> pageMyApplications(long page, long size, Integer status);

    /**
     * 管理员查看全部申请列表（分页，按状态/关键词筛选）
     */
    Page<AdmissionApplicationVO> pageAllApplications(long page, long size, Integer status, String keyword);

    /**
     * 管理员审核（通过/拒绝）
     */
    void review(Long id, AdmissionReviewDTO dto);
}
