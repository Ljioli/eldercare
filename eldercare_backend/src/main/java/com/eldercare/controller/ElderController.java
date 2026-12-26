package com.eldercare.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eldercare.common.RequireRole;
import com.eldercare.common.Result;
import com.eldercare.common.RoleConstants;
import com.eldercare.dto.ElderUpdateDTO;
import com.eldercare.service.ElderService;
import com.eldercare.vo.ElderDetailVO;
import com.eldercare.vo.ElderVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 老人档案接口（仅管理员）
 */
@RestController
@RequestMapping("/elder")
@RequireRole(RoleConstants.ADMIN)
public class ElderController {

    private final ElderService elderService;

    public ElderController(ElderService elderService) {
        this.elderService = elderService;
    }

    /**
     * 分页查询老人档案（列表不含身份证号）
     */
    @GetMapping("/page")
    public Result<Page<ElderVO>> page(@RequestParam(defaultValue = "1") long page,
                                      @RequestParam(defaultValue = "10") long size,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Integer status,
                                      @RequestParam(required = false) Integer careLevel) {
        return Result.success(elderService.pageElders(page, size, keyword, status, careLevel));
    }

    /**
     * 老人档案详情（含身份证号，仅管理员）
     */
    @GetMapping("/{id}")
    public Result<ElderDetailVO> detail(@PathVariable Long id) {
        return Result.success(elderService.detail(id));
    }

    /**
     * 编辑老人档案
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ElderUpdateDTO dto) {
        elderService.update(id, dto);
        return Result.success();
    }

    /**
     * 变更老人状态（待入住→在住、在住→外出、在住/外出→退住）
     */
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        elderService.changeStatus(id, status);
        return Result.success();
    }
}
