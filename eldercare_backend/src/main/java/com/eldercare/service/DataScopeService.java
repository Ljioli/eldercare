package com.eldercare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eldercare.common.BusinessException;
import com.eldercare.common.ResultCode;
import com.eldercare.common.RoleConstants;
import com.eldercare.entity.CaregiverAssignment;
import com.eldercare.entity.FamilyElder;
import com.eldercare.mapper.CaregiverAssignmentMapper;
import com.eldercare.mapper.FamilyElderMapper;
import org.springframework.stereotype.Service;

/**
 * 数据范围校验工具
 * <p>校验当前用户是否有权访问某位老人的数据：</p>
 * <ul>
 *     <li>家属：是否在 family_elder 中绑定该老人</li>
 *     <li>护工：是否在 caregiver_assignment 中负责该老人</li>
 *     <li>管理员：默认放行</li>
 * </ul>
 * <p>本模块仅提供校验方法，具体业务接口在后续模块调用。</p>
 */
@Service
public class DataScopeService {

    private final FamilyElderMapper familyElderMapper;
    private final CaregiverAssignmentMapper caregiverAssignmentMapper;

    public DataScopeService(FamilyElderMapper familyElderMapper,
                            CaregiverAssignmentMapper caregiverAssignmentMapper) {
        this.familyElderMapper = familyElderMapper;
        this.caregiverAssignmentMapper = caregiverAssignmentMapper;
    }

    /**
     * 校验家属是否绑定某老人（不抛异常，返回布尔值）
     */
    public boolean isFamilyBoundToElder(Long familyUserId, Long elderId) {
        if (familyUserId == null || elderId == null) {
            return false;
        }
        Long count = familyElderMapper.selectCount(new LambdaQueryWrapper<FamilyElder>()
                .eq(FamilyElder::getUserId, familyUserId)
                .eq(FamilyElder::getElderId, elderId));
        return count != null && count > 0;
    }

    /**
     * 校验护工是否负责某老人（不抛异常，返回布尔值）
     */
    public boolean isCaregiverAssignedToElder(Long caregiverUserId, Long elderId) {
        if (caregiverUserId == null || elderId == null) {
            return false;
        }
        Long count = caregiverAssignmentMapper.selectCount(new LambdaQueryWrapper<CaregiverAssignment>()
                .eq(CaregiverAssignment::getCaregiverId, caregiverUserId)
                .eq(CaregiverAssignment::getElderId, elderId)
                .eq(CaregiverAssignment::getStatus, 1));
        return count != null && count > 0;
    }

    /**
     * 校验当前用户是否有权访问某老人（按角色分派），无权则抛 403
     *
     * @param role    当前用户角色
     * @param userId  当前用户ID
     * @param elderId 目标老人ID
     */
    public void checkAccess(Integer role, Long userId, Long elderId) {
        if (role == null) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (role == RoleConstants.ADMIN) {
            return;
        }
        if (role == RoleConstants.FAMILY) {
            if (!isFamilyBoundToElder(userId, elderId)) {
                throw new BusinessException(ResultCode.FORBIDDEN);
            }
            return;
        }
        if (role == RoleConstants.CAREGIVER) {
            if (!isCaregiverAssignedToElder(userId, elderId)) {
                throw new BusinessException(ResultCode.FORBIDDEN);
            }
            return;
        }
        throw new BusinessException(ResultCode.FORBIDDEN);
    }
}
