package com.eldercare.service;

import com.eldercare.common.BusinessException;
import com.eldercare.common.RoleConstants;
import com.eldercare.entity.CaregiverAssignment;
import com.eldercare.entity.FamilyElder;
import com.eldercare.mapper.CaregiverAssignmentMapper;
import com.eldercare.mapper.FamilyElderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 数据范围校验工具单元测试
 * <p>覆盖：家属绑定/未绑定、护工负责/未负责、管理员放行、无权限抛 403。</p>
 */
class DataScopeServiceTest {

    private FamilyElderMapper familyElderMapper;
    private CaregiverAssignmentMapper caregiverAssignmentMapper;
    private DataScopeService dataScopeService;

    @BeforeEach
    void setUp() {
        familyElderMapper = mock(FamilyElderMapper.class);
        caregiverAssignmentMapper = mock(CaregiverAssignmentMapper.class);
        dataScopeService = new DataScopeService(familyElderMapper, caregiverAssignmentMapper);
    }

    // ---------- 家属绑定校验 ----------

    @Test
    void testFamilyBoundToElder_shouldReturnTrue() {
        when(familyElderMapper.selectCount(any())).thenReturn(1L);
        assertTrue(dataScopeService.isFamilyBoundToElder(2L, 1L));
    }

    @Test
    void testFamilyNotBoundToElder_shouldReturnFalse() {
        when(familyElderMapper.selectCount(any())).thenReturn(0L);
        assertFalse(dataScopeService.isFamilyBoundToElder(2L, 99L));
    }

    // ---------- 护工负责校验 ----------

    @Test
    void testCaregiverAssignedToElder_shouldReturnTrue() {
        when(caregiverAssignmentMapper.selectCount(any())).thenReturn(1L);
        assertTrue(dataScopeService.isCaregiverAssignedToElder(4L, 1L));
    }

    @Test
    void testCaregiverNotAssignedToElder_shouldReturnFalse() {
        when(caregiverAssignmentMapper.selectCount(any())).thenReturn(0L);
        assertFalse(dataScopeService.isCaregiverAssignedToElder(4L, 99L));
    }

    // ---------- checkAccess 按角色分派 ----------

    @Test
    void testCheckAccess_adminAlwaysAllowed() {
        // 管理员无需查任何表，直接放行
        assertDoesNotThrow(() -> dataScopeService.checkAccess(RoleConstants.ADMIN, 1L, 999L));
    }

    @Test
    void testCheckAccess_familyBoundAllowed() {
        when(familyElderMapper.selectCount(any())).thenReturn(1L);
        assertDoesNotThrow(() -> dataScopeService.checkAccess(RoleConstants.FAMILY, 2L, 1L));
    }

    @Test
    void testCheckAccess_familyNotBoundForbidden() {
        when(familyElderMapper.selectCount(any())).thenReturn(0L);
        assertThrows(BusinessException.class,
                () -> dataScopeService.checkAccess(RoleConstants.FAMILY, 2L, 99L));
    }

    @Test
    void testCheckAccess_caregiverAssignedAllowed() {
        when(caregiverAssignmentMapper.selectCount(any())).thenReturn(1L);
        assertDoesNotThrow(() -> dataScopeService.checkAccess(RoleConstants.CAREGIVER, 4L, 1L));
    }

    @Test
    void testCheckAccess_caregiverNotAssignedForbidden() {
        when(caregiverAssignmentMapper.selectCount(any())).thenReturn(0L);
        assertThrows(BusinessException.class,
                () -> dataScopeService.checkAccess(RoleConstants.CAREGIVER, 4L, 99L));
    }
}
