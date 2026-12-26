package com.eldercare.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eldercare.common.RequireRole;
import com.eldercare.common.Result;
import com.eldercare.common.RoleConstants;
import com.eldercare.dto.AdmissionApplyDTO;
import com.eldercare.dto.AdmissionReviewDTO;
import com.eldercare.service.AdmissionService;
import com.eldercare.vo.AdmissionApplicationVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 入住申请接口
 * <p>提交/我的申请仅家属；审核/全部申请仅管理员。</p>
 */
@RestController
@RequestMapping("/admission")
public class AdmissionController {

    private final AdmissionService admissionService;

    public AdmissionController(AdmissionService admissionService) {
        this.admissionService = admissionService;
    }

    /**
     * 家属提交入住申请
     */
    @PostMapping("/apply")
    @RequireRole(RoleConstants.FAMILY)
    public Result<Void> apply(@Valid @RequestBody AdmissionApplyDTO dto) {
        admissionService.apply(dto);
        return Result.success();
    }

    /**
     * 家属查看自己的申请列表
     */
    @GetMapping("/my")
    @RequireRole(RoleConstants.FAMILY)
    public Result<Page<AdmissionApplicationVO>> myApplications(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status) {
        return Result.success(admissionService.pageMyApplications(page, size, status));
    }

    /**
     * 管理员查看全部申请列表
     */
    @GetMapping("/page")
    @RequireRole(RoleConstants.ADMIN)
    public Result<Page<AdmissionApplicationVO>> allApplications(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(admissionService.pageAllApplications(page, size, status, keyword));
    }

    /**
     * 管理员审核（通过/拒绝）
     */
    @PostMapping("/review/{id}")
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> review(@PathVariable Long id, @Valid @RequestBody AdmissionReviewDTO dto) {
        admissionService.review(id, dto);
        return Result.success();
    }
}
