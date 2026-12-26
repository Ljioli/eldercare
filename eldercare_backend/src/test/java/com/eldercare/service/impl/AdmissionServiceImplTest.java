package com.eldercare.service.impl;

import com.eldercare.common.BusinessException;
import com.eldercare.common.UserContext;
import com.eldercare.dto.AdmissionApplyDTO;
import com.eldercare.dto.AdmissionReviewDTO;
import com.eldercare.entity.AdmissionApplication;
import com.eldercare.entity.Elder;
import com.eldercare.mapper.AdmissionApplicationMapper;
import com.eldercare.mapper.ElderMapper;
import com.eldercare.mapper.SysUserMapper;
import com.eldercare.service.OperationLogService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 入住申请服务单元测试
 * <p>覆盖：提交申请、审核通过自动建档、拒绝必填原因、重复审核拒绝。</p>
 */
class AdmissionServiceImplTest {

    private AdmissionApplicationMapper admissionMapper;
    private ElderMapper elderMapper;
    private SysUserMapper sysUserMapper;
    private OperationLogService operationLogService;
    private AdmissionServiceImpl service;

    @BeforeEach
    void setUp() {
        admissionMapper = mock(AdmissionApplicationMapper.class);
        elderMapper = mock(ElderMapper.class);
        sysUserMapper = mock(SysUserMapper.class);
        operationLogService = mock(OperationLogService.class);
        service = new AdmissionServiceImpl(admissionMapper, elderMapper, sysUserMapper, operationLogService);
        // 模拟管理员登录上下文
        UserContext.set(1L, "admin", 0);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void testApply_shouldInsertPendingApplication() {
        AdmissionApplyDTO dto = new AdmissionApplyDTO();
        dto.setElderName("测试老人");
        dto.setGender(1);

        service.apply(dto);

        verify(admissionMapper).insert(any(AdmissionApplication.class));
    }

    @Test
    void testReviewApprove_shouldCreateElderAndLink() {
        AdmissionApplication app = new AdmissionApplication();
        app.setId(10L);
        app.setStatus(0); // 待审核
        app.setElderName("张三");
        app.setGender(1);
        app.setCareLevel(2);
        when(admissionMapper.selectById(10L)).thenReturn(app);
        // 模拟 elder 插入后回填 id
        when(elderMapper.insert(any(Elder.class))).thenAnswer(inv -> {
            Elder e = inv.getArgument(0);
            e.setId(100L);
            return 1;
        });

        AdmissionReviewDTO dto = new AdmissionReviewDTO();
        dto.setResult(1); // 通过

        service.review(10L, dto);

        // 老人档案已建立并回填到申请
        verify(elderMapper).insert(any(Elder.class));
        assertEquals(100L, app.getElderId());
        assertEquals(1, app.getStatus());
        verify(admissionMapper).updateById(app);
    }

    @Test
    void testReviewRejectWithoutReason_shouldThrow() {
        AdmissionApplication app = new AdmissionApplication();
        app.setId(11L);
        app.setStatus(0);
        when(admissionMapper.selectById(11L)).thenReturn(app);

        AdmissionReviewDTO dto = new AdmissionReviewDTO();
        dto.setResult(2); // 拒绝，未填原因

        assertThrows(BusinessException.class, () -> service.review(11L, dto));
    }

    @Test
    void testReviewRejectWithReason_shouldSetRejected() {
        AdmissionApplication app = new AdmissionApplication();
        app.setId(12L);
        app.setStatus(0);
        app.setElderName("李四");
        when(admissionMapper.selectById(12L)).thenReturn(app);

        AdmissionReviewDTO dto = new AdmissionReviewDTO();
        dto.setResult(2);
        dto.setRejectReason("床位不足");

        service.review(12L, dto);

        assertEquals(2, app.getStatus());
        assertEquals("床位不足", app.getRejectReason());
        verify(admissionMapper).updateById(app);
    }

    @Test
    void testReviewAlreadyReviewed_shouldThrow() {
        AdmissionApplication app = new AdmissionApplication();
        app.setId(13L);
        app.setStatus(1); // 已通过，非待审核
        when(admissionMapper.selectById(13L)).thenReturn(app);

        AdmissionReviewDTO dto = new AdmissionReviewDTO();
        dto.setResult(1);

        assertThrows(BusinessException.class, () -> service.review(13L, dto));
    }
}
