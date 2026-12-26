package com.eldercare.service.impl;

import com.eldercare.common.BusinessException;
import com.eldercare.common.UserContext;
import com.eldercare.entity.Bed;
import com.eldercare.entity.Elder;
import com.eldercare.mapper.BedMapper;
import com.eldercare.mapper.ElderMapper;
import com.eldercare.mapper.RoomMapper;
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
 * 房间床位服务单元测试
 * <p>覆盖：床位重复分配、占用床不可再分、维修床不可分、一人一床、换床释放旧床、越权（角色由拦截器保证）。</p>
 */
class RoomBedServiceImplTest {

    private RoomMapper roomMapper;
    private BedMapper bedMapper;
    private ElderMapper elderMapper;
    private OperationLogService operationLogService;
    private RoomBedServiceImpl service;

    @BeforeEach
    void setUp() {
        roomMapper = mock(RoomMapper.class);
        bedMapper = mock(BedMapper.class);
        elderMapper = mock(ElderMapper.class);
        operationLogService = mock(OperationLogService.class);
        service = new RoomBedServiceImpl(roomMapper, bedMapper, elderMapper, operationLogService);
        UserContext.set(1L, "admin", 0);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void testAssignBed_success() {
        Elder elder = new Elder();
        elder.setId(1L);
        elder.setStatus(0); // 待入住
        when(elderMapper.selectById(1L)).thenReturn(elder);

        Bed bed = new Bed();
        bed.setId(10L);
        bed.setStatus(0); // 空闲
        when(bedMapper.selectById(10L)).thenReturn(bed);
        when(bedMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        service.assignBed(1L, 10L);

        assertEquals(1, bed.getStatus()); // 占用
        assertEquals(1L, bed.getElderId());
        assertEquals(1, elder.getStatus()); // 在住
        verify(bedMapper).updateById(bed);
        verify(elderMapper).updateById(elder);
    }

    @Test
    void testAssignBed_occupiedBed_shouldThrow() {
        Elder elder = new Elder();
        elder.setId(1L);
        elder.setStatus(0);
        when(elderMapper.selectById(1L)).thenReturn(elder);

        Bed bed = new Bed();
        bed.setId(11L);
        bed.setStatus(1); // 已占用
        when(bedMapper.selectById(11L)).thenReturn(bed);

        assertThrows(BusinessException.class, () -> service.assignBed(1L, 11L));
    }

    @Test
    void testAssignBed_repairBed_shouldThrow() {
        Elder elder = new Elder();
        elder.setId(1L);
        elder.setStatus(0);
        when(elderMapper.selectById(1L)).thenReturn(elder);

        Bed bed = new Bed();
        bed.setId(12L);
        bed.setStatus(2); // 维修中
        when(bedMapper.selectById(12L)).thenReturn(bed);

        assertThrows(BusinessException.class, () -> service.assignBed(1L, 12L));
    }

    @Test
    void testAssignBed_elderAlreadyHasBed_shouldThrow() {
        Elder elder = new Elder();
        elder.setId(1L);
        elder.setStatus(0);
        when(elderMapper.selectById(1L)).thenReturn(elder);

        Bed bed = new Bed();
        bed.setId(13L);
        bed.setStatus(0);
        when(bedMapper.selectById(13L)).thenReturn(bed);
        // 老人已占一张床
        when(bedMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        assertThrows(BusinessException.class, () -> service.assignBed(1L, 13L));
    }

    @Test
    void testAssignBed_elderNotPending_shouldThrow() {
        Elder elder = new Elder();
        elder.setId(1L);
        elder.setStatus(1); // 已在住
        when(elderMapper.selectById(1L)).thenReturn(elder);

        Bed bed = new Bed();
        bed.setId(14L);
        bed.setStatus(0);
        when(bedMapper.selectById(14L)).thenReturn(bed);

        assertThrows(BusinessException.class, () -> service.assignBed(1L, 14L));
    }

    @Test
    void testChangeBed_releaseOldAndAssignNew() {
        Elder elder = new Elder();
        elder.setId(1L);
        elder.setStatus(1); // 在住
        when(elderMapper.selectById(1L)).thenReturn(elder);

        Bed oldBed = new Bed();
        oldBed.setId(20L);
        oldBed.setStatus(1);
        oldBed.setElderId(1L);
        when(bedMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(oldBed);

        Bed newBed = new Bed();
        newBed.setId(21L);
        newBed.setStatus(0);
        when(bedMapper.selectById(21L)).thenReturn(newBed);

        service.changeBed(1L, 21L);

        // 旧床释放（通过 update(null, wrapper) 显式置空）
        verify(bedMapper).update(org.mockito.ArgumentMatchers.isNull(),
                any(com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper.class));
        // 新床占用
        assertEquals(1, newBed.getStatus());
        assertEquals(1L, newBed.getElderId());
        verify(bedMapper).updateById(newBed);
    }
}
