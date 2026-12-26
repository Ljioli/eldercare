package com.eldercare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eldercare.common.BusinessException;
import com.eldercare.common.UserContext;
import com.eldercare.dto.AdmissionApplyDTO;
import com.eldercare.dto.AdmissionReviewDTO;
import com.eldercare.entity.AdmissionApplication;
import com.eldercare.entity.Elder;
import com.eldercare.mapper.AdmissionApplicationMapper;
import com.eldercare.mapper.ElderMapper;
import com.eldercare.mapper.SysUserMapper;
import com.eldercare.entity.SysUser;
import com.eldercare.service.AdmissionService;
import com.eldercare.service.OperationLogService;
import com.eldercare.vo.AdmissionApplicationVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 入住申请服务实现
 */
@Service
public class AdmissionServiceImpl implements AdmissionService {

    /** 申请状态 */
    private static final int STATUS_PENDING = 0;   // 待审核
    private static final int STATUS_APPROVED = 1;  // 已通过
    private static final int STATUS_REJECTED = 2;  // 已驳回

    private final AdmissionApplicationMapper admissionMapper;
    private final ElderMapper elderMapper;
    private final SysUserMapper sysUserMapper;
    private final OperationLogService operationLogService;

    public AdmissionServiceImpl(AdmissionApplicationMapper admissionMapper,
                                ElderMapper elderMapper,
                                SysUserMapper sysUserMapper,
                                OperationLogService operationLogService) {
        this.admissionMapper = admissionMapper;
        this.elderMapper = elderMapper;
        this.sysUserMapper = sysUserMapper;
        this.operationLogService = operationLogService;
    }

    @Override
    public void apply(AdmissionApplyDTO dto) {
        AdmissionApplication app = new AdmissionApplication();
        app.setApplicantId(UserContext.getUserId());
        app.setElderName(dto.getElderName());
        app.setGender(dto.getGender());
        app.setBirthDate(dto.getBirthDate());
        app.setCareLevel(dto.getCareLevel());
        app.setDietTaboo(dto.getDietTaboo());
        app.setMedicalHistory(dto.getMedicalHistory());
        app.setEmergencyContact(dto.getEmergencyContact());
        app.setEmergencyPhone(dto.getEmergencyPhone());
        app.setExpectedDate(dto.getExpectedDate());
        app.setRemark(dto.getRemark());
        app.setStatus(STATUS_PENDING);
        admissionMapper.insert(app);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "入住申请",
                "提交入住申请：" + dto.getElderName(), "POST /admission/apply",
                "elderName=" + dto.getElderName(), null, 1);
    }

    @Override
    public Page<AdmissionApplicationVO> pageMyApplications(long page, long size, Integer status) {
        LambdaQueryWrapper<AdmissionApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdmissionApplication::getApplicantId, UserContext.getUserId());
        if (status != null) {
            wrapper.eq(AdmissionApplication::getStatus, status);
        }
        wrapper.orderByDesc(AdmissionApplication::getCreateTime);
        return toVOPage(admissionMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @Override
    public Page<AdmissionApplicationVO> pageAllApplications(long page, long size, Integer status, String keyword) {
        LambdaQueryWrapper<AdmissionApplication> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(AdmissionApplication::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(AdmissionApplication::getElderName, keyword)
                    .or().like(AdmissionApplication::getEmergencyContact, keyword));
        }
        wrapper.orderByDesc(AdmissionApplication::getCreateTime);
        return toVOPage(admissionMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @Override
    @Transactional
    public void review(Long id, AdmissionReviewDTO dto) {
        AdmissionApplication app = admissionMapper.selectById(id);
        if (app == null) {
            throw new BusinessException("申请不存在");
        }
        // 同一申请不能重复审核
        if (app.getStatus() != STATUS_PENDING) {
            throw new BusinessException("该申请已审核，不能重复操作");
        }

        if (dto.getResult() == STATUS_APPROVED) {
            // 通过：自动建立老人档案（状态待入住），并与申请关联
            Elder elder = new Elder();
            elder.setName(app.getElderName());
            elder.setGender(app.getGender());
            elder.setBirthDate(app.getBirthDate());
            elder.setCareLevel(app.getCareLevel());
            elder.setDietTaboo(app.getDietTaboo());
            elder.setMedicalHistory(app.getMedicalHistory());
            elder.setEmergencyContact(app.getEmergencyContact());
            elder.setEmergencyPhone(app.getEmergencyPhone());
            elder.setHealthLevel(1);
            elder.setStatus(0); // 待入住
            elderMapper.insert(elder);

            app.setElderId(elder.getId());
            app.setStatus(STATUS_APPROVED);
            app.setReviewTime(LocalDateTime.now());
            app.setReviewerId(UserContext.getUserId());
            admissionMapper.updateById(app);

            operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "入住审核",
                    "通过入住申请：" + app.getElderName() + "，建立老人档案", "POST /admission/review/" + id,
                    "id=" + id + ",result=通过", null, 1);
        } else if (dto.getResult() == STATUS_REJECTED) {
            // 拒绝：必填原因
            if (!StringUtils.hasText(dto.getRejectReason())) {
                throw new BusinessException("拒绝申请时必须填写原因");
            }
            app.setStatus(STATUS_REJECTED);
            app.setRejectReason(dto.getRejectReason());
            app.setReviewTime(LocalDateTime.now());
            app.setReviewerId(UserContext.getUserId());
            admissionMapper.updateById(app);

            operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "入住审核",
                    "拒绝入住申请：" + app.getElderName(), "POST /admission/review/" + id,
                    "id=" + id + ",result=拒绝", null, 1);
        } else {
            throw new BusinessException("审核结果参数不合法");
        }
    }

    private Page<AdmissionApplicationVO> toVOPage(Page<AdmissionApplication> pageResult) {
        // 批量查申请人姓名
        List<Long> applicantIds = pageResult.getRecords().stream()
                .map(AdmissionApplication::getApplicantId).distinct().toList();
        Map<Long, String> nameMap = applicantIds.isEmpty() ? Map.of()
                : sysUserMapper.selectBatchIds(applicantIds).stream()
                        .collect(Collectors.toMap(SysUser::getId,
                                u -> u.getRealName() == null ? u.getUsername() : u.getRealName(),
                                (a, b) -> a));

        Page<AdmissionApplicationVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream()
                .map(a -> toVO(a, nameMap.get(a.getApplicantId())))
                .toList());
        return voPage;
    }

    private AdmissionApplicationVO toVO(AdmissionApplication a, String applicantName) {
        AdmissionApplicationVO vo = new AdmissionApplicationVO();
        vo.setId(a.getId());
        vo.setElderId(a.getElderId());
        vo.setApplicantId(a.getApplicantId());
        vo.setApplicantName(applicantName);
        vo.setElderName(a.getElderName());
        vo.setGender(a.getGender());
        vo.setGenderName(a.getGender() != null && a.getGender() == 2 ? "女" : "男");
        vo.setBirthDate(a.getBirthDate());
        vo.setCareLevel(a.getCareLevel());
        vo.setCareLevelName(careLevelName(a.getCareLevel()));
        vo.setDietTaboo(a.getDietTaboo());
        vo.setMedicalHistory(a.getMedicalHistory());
        vo.setEmergencyContact(a.getEmergencyContact());
        vo.setEmergencyPhone(a.getEmergencyPhone());
        vo.setExpectedDate(a.getExpectedDate());
        vo.setStatus(a.getStatus());
        vo.setStatusName(statusName(a.getStatus()));
        vo.setRejectReason(a.getRejectReason());
        vo.setRemark(a.getRemark());
        vo.setReviewTime(a.getReviewTime());
        vo.setCreateTime(a.getCreateTime());
        return vo;
    }

    private String statusName(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case STATUS_PENDING -> "待审核";
            case STATUS_APPROVED -> "已通过";
            case STATUS_REJECTED -> "已驳回";
            case 3 -> "已入住";
            default -> "未知";
        };
    }

    private String careLevelName(Integer level) {
        if (level == null) return "未知";
        return switch (level) {
            case 1 -> "一级护理";
            case 2 -> "二级护理";
            case 3 -> "三级护理";
            case 4 -> "特级护理";
            default -> "未知";
        };
    }
}
