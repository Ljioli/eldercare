package com.eldercare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eldercare.common.BusinessException;
import com.eldercare.common.UserContext;
import com.eldercare.dto.ElderUpdateDTO;
import com.eldercare.entity.Bed;
import com.eldercare.entity.Elder;
import com.eldercare.mapper.BedMapper;
import com.eldercare.mapper.ElderMapper;
import com.eldercare.service.ElderService;
import com.eldercare.service.OperationLogService;
import com.eldercare.vo.ElderDetailVO;
import com.eldercare.vo.ElderVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 老人档案服务实现（仅管理员）
 */
@Service
public class ElderServiceImpl implements ElderService {

    /** 老人状态 */
    private static final int STATUS_PENDING = 0; // 待入住
    private static final int STATUS_LIVING = 1;  // 在住
    private static final int STATUS_OUT = 2;     // 外出
    private static final int STATUS_EXIT = 3;    // 退住

    private final ElderMapper elderMapper;
    private final BedMapper bedMapper;
    private final OperationLogService operationLogService;

    public ElderServiceImpl(ElderMapper elderMapper, BedMapper bedMapper, OperationLogService operationLogService) {
        this.elderMapper = elderMapper;
        this.bedMapper = bedMapper;
        this.operationLogService = operationLogService;
    }

    @Override
    public Page<ElderVO> pageElders(long page, long size, String keyword, Integer status, Integer careLevel) {
        LambdaQueryWrapper<Elder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Elder::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(Elder::getStatus, status);
        }
        if (careLevel != null) {
            wrapper.eq(Elder::getCareLevel, careLevel);
        }
        wrapper.orderByDesc(Elder::getCreateTime);

        Page<Elder> pageResult = elderMapper.selectPage(new Page<>(page, size), wrapper);
        Page<ElderVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    public ElderDetailVO detail(Long id) {
        Elder elder = requireElder(id);
        return toDetailVO(elder);
    }

    @Override
    public void update(Long id, ElderUpdateDTO dto) {
        Elder elder = requireElder(id);
        elder.setName(dto.getName());
        elder.setGender(dto.getGender());
        elder.setAge(dto.getAge());
        elder.setIdCard(dto.getIdCard());
        elder.setPhone(dto.getPhone());
        elder.setBirthDate(dto.getBirthDate());
        elder.setMedicalHistory(dto.getMedicalHistory());
        elder.setAllergy(dto.getAllergy());
        elder.setDietTaboo(dto.getDietTaboo());
        elder.setEmergencyContact(dto.getEmergencyContact());
        elder.setEmergencyPhone(dto.getEmergencyPhone());
        elder.setHealthLevel(dto.getHealthLevel());
        elder.setCareLevel(dto.getCareLevel());
        elderMapper.updateById(elder);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "老人档案",
                "编辑老人档案：" + elder.getName(), "PUT /elder/" + id, "id=" + id, null, 1);
    }

    @Override
    @Transactional
    public void changeStatus(Long id, Integer targetStatus) {
        Elder elder = requireElder(id);
        int from = elder.getStatus() == null ? STATUS_PENDING : elder.getStatus();
        int to = targetStatus == null ? -1 : targetStatus;

        // 校验状态流转合法性
        boolean legal = switch (from) {
            case STATUS_PENDING -> to == STATUS_LIVING; // 待入住→在住（分配床位后）
            case STATUS_LIVING -> to == STATUS_OUT || to == STATUS_EXIT; // 在住→外出/退住
            case STATUS_OUT -> to == STATUS_LIVING || to == STATUS_EXIT; // 外出→在住/退住
            case STATUS_EXIT -> false; // 退住不可再流转
            default -> false;
        };
        if (!legal) {
            throw new BusinessException("非法状态流转：" + statusName(from) + " → " + statusName(to));
        }

        // 退住时自动释放床位
        if (to == STATUS_EXIT) {
            releaseBedOfElder(id);
        }

        elder.setStatus(to);
        elderMapper.updateById(elder);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "老人档案",
                "变更老人状态：" + elder.getName() + "（" + statusName(from) + " → " + statusName(to) + "）",
                "PUT /elder/" + id + "/status", "id=" + id + ",status=" + to, null, 1);
    }

    /**
     * 释放老人占用的床位（退住/换床时调用）
     */
    public void releaseBedOfElder(Long elderId) {
        Bed bed = bedMapper.selectOne(new LambdaQueryWrapper<Bed>().eq(Bed::getElderId, elderId));
        if (bed != null) {
            // 用 LambdaUpdateWrapper 显式置空 elder_id（updateById 默认忽略 null 字段）
            bedMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Bed>()
                    .eq(Bed::getId, bed.getId())
                    .set(Bed::getElderId, null)
                    .set(Bed::getStatus, 0));
        }
    }

    private Elder requireElder(Long id) {
        Elder elder = elderMapper.selectById(id);
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        return elder;
    }

    private ElderVO toVO(Elder e) {
        ElderVO vo = new ElderVO();
        vo.setId(e.getId());
        vo.setName(e.getName());
        vo.setGender(e.getGender());
        vo.setGenderName(e.getGender() != null && e.getGender() == 2 ? "女" : "男");
        vo.setAge(e.getAge());
        vo.setPhone(e.getPhone());
        vo.setBirthDate(e.getBirthDate());
        vo.setMedicalHistory(e.getMedicalHistory());
        vo.setAllergy(e.getAllergy());
        vo.setDietTaboo(e.getDietTaboo());
        vo.setEmergencyContact(e.getEmergencyContact());
        vo.setEmergencyPhone(e.getEmergencyPhone());
        vo.setHealthLevel(e.getHealthLevel());
        vo.setCareLevel(e.getCareLevel());
        vo.setCareLevelName(careLevelName(e.getCareLevel()));
        vo.setStatus(e.getStatus());
        vo.setStatusName(statusName(e.getStatus()));
        vo.setCreateTime(e.getCreateTime());
        return vo;
    }

    private ElderDetailVO toDetailVO(Elder e) {
        ElderDetailVO vo = new ElderDetailVO();
        vo.setId(e.getId());
        vo.setName(e.getName());
        vo.setGender(e.getGender());
        vo.setGenderName(e.getGender() != null && e.getGender() == 2 ? "女" : "男");
        vo.setAge(e.getAge());
        vo.setIdCard(e.getIdCard());
        vo.setPhone(e.getPhone());
        vo.setBirthDate(e.getBirthDate());
        vo.setMedicalHistory(e.getMedicalHistory());
        vo.setAllergy(e.getAllergy());
        vo.setDietTaboo(e.getDietTaboo());
        vo.setEmergencyContact(e.getEmergencyContact());
        vo.setEmergencyPhone(e.getEmergencyPhone());
        vo.setHealthLevel(e.getHealthLevel());
        vo.setHealthLevelName(healthLevelName(e.getHealthLevel()));
        vo.setCareLevel(e.getCareLevel());
        vo.setCareLevelName(careLevelName(e.getCareLevel()));
        vo.setStatus(e.getStatus());
        vo.setStatusName(statusName(e.getStatus()));
        return vo;
    }

    private String statusName(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case STATUS_PENDING -> "待入住";
            case STATUS_LIVING -> "在住";
            case STATUS_OUT -> "外出";
            case STATUS_EXIT -> "退住";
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

    private String healthLevelName(Integer level) {
        if (level == null) return "未知";
        return switch (level) {
            case 1 -> "自理";
            case 2 -> "半自理";
            case 3 -> "不能自理";
            default -> "未知";
        };
    }
}
