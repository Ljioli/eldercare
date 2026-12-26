package com.eldercare.service.impl;

import com.eldercare.common.BusinessException;
import com.eldercare.common.UserContext;
import com.eldercare.entity.Bed;
import com.eldercare.entity.Elder;
import com.eldercare.mapper.BedMapper;
import com.eldercare.mapper.ElderMapper;
import com.eldercare.service.OperationLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 老人档案服务单元测试
 * <p>覆盖：状态流转校验（合法/非法）、退住释放床位。</p>
 */
class ElderServiceImplTest {

    private ElderMapper elderMapper;
    private BedMapper bedMapper;
    private OperationLogService operationLogService;
    private ElderServiceImpl service;

    @BeforeEach
    void setUp() {
        elderMapper = mock(ElderMapper.class);
        bedMapper = mock(BedMapper.class);
        operationLogService = mock(OperationLogService.class);
        service = new ElderServiceImpl(elderMapper, bedMapper, operationLogService);
        UserContext.set(1L, "admin", 0);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void testChangeStatus_pendingToLiving_legal() {
        Elder elder = new Elder();
        elder.setId(1L);
        elder.setName("张三");
        elder.setStatus(0); // 待入住
        when(elderMapper.selectById(1L)).thenReturn(elder);

        service.changeStatus(1L, 1); // 在住

        assertEquals(1, elder.getStatus());
        verify(elderMapper).updateById(elder);
    }

    @Test
    void testChangeStatus_livingToExit_releaseBed() {
        Elder elder = new Elder();
        elder.setId(2L);
        elder.setName("李四");
        elder.setStatus(1); // 在住
        when(elderMapper.selectById(2L)).thenReturn(elder);

        // 老人占用了一张床
        Bed bed = new Bed();
        bed.setId(50L);
        bed.setStatus(1);
        bed.setElderId(2L);
        when(bedMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(bed);

        service.changeStatus(2L, 3); // 退住

        assertEquals(3, elder.getStatus());
        // 床位被释放（通过 update(null, wrapper) 显式置空）
        verify(bedMapper).update(org.mockito.ArgumentMatchers.isNull(),
                any(com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper.class));
    }

    @Test
    void testChangeStatus_exitToLiving_illegal() {
        Elder elder = new Elder();
        elder.setId(3L);
        elder.setStatus(3); // 退住
        when(elderMapper.selectById(3L)).thenReturn(elder);

        assertThrows(BusinessException.class, () -> service.changeStatus(3L, 1));
    }

    @Test
    void testChangeStatus_pendingToExit_illegal() {
        Elder elder = new Elder();
        elder.setId(4L);
        elder.setStatus(0); // 待入住，不能直接退住
        when(elderMapper.selectById(4L)).thenReturn(elder);

        assertThrows(BusinessException.class, () -> service.changeStatus(4L, 3));
    }
}
