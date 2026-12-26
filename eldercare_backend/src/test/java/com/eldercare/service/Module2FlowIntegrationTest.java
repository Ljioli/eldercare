package com.eldercare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eldercare.common.BusinessException;
import com.eldercare.common.UserContext;
import com.eldercare.dto.AdmissionApplyDTO;
import com.eldercare.dto.AdmissionReviewDTO;
import com.eldercare.entity.AdmissionApplication;
import com.eldercare.entity.Bed;
import com.eldercare.entity.Elder;
import com.eldercare.mapper.AdmissionApplicationMapper;
import com.eldercare.mapper.BedMapper;
import com.eldercare.mapper.ElderMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 模块2 端到端业务流程集成测试（依赖真实 MySQL 数据库）
 * <p>验证核心验收链路：提交申请→审核通过建档→分配床位→退住释放→重复分配拒绝。</p>
 * <p>运行需设置环境变量 DB_PASSWORD 与 JWT_SECRET。</p>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "jwt.secret=integration-test-secret-key-at-least-32-bytes-long",
        "jwt.expire=3600000"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class Module2FlowIntegrationTest {

    @Autowired
    private AdmissionService admissionService;
    @Autowired
    private ElderService elderService;
    @Autowired
    private RoomBedService roomBedService;
    @Autowired
    private AdmissionApplicationMapper admissionMapper;
    @Autowired
    private ElderMapper elderMapper;
    @Autowired
    private BedMapper bedMapper;

    private static Long createdElderId;
    private static Long createdBedId;

    @BeforeEach
    void setUp() {
        // 模拟管理员（审核/建档/床位操作均为管理员）
        UserContext.set(1L, "admin", 0);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @Order(1)
    void testFullFlow_applyApproveAssignBed() {
        // 1. 家属提交申请（用家属角色上下文）
        UserContext.set(2L, "family01", 1);
        AdmissionApplyDTO apply = new AdmissionApplyDTO();
        apply.setElderName("集成测试老人");
        apply.setGender(1);
        apply.setCareLevel(2);
        apply.setMedicalHistory("高血压");
        admissionService.apply(apply);
        UserContext.set(1L, "admin", 0);

        // 2. 找到该申请并审核通过
        AdmissionApplication app = admissionMapper.selectOne(new LambdaQueryWrapper<AdmissionApplication>()
                .eq(AdmissionApplication::getElderName, "集成测试老人")
                .orderByDesc(AdmissionApplication::getId)
                .last("LIMIT 1"));
        assertNotNull(app, "应能查到提交的申请");
        assertEquals(0, app.getStatus(), "提交后状态应为待审核");

        AdmissionReviewDTO review = new AdmissionReviewDTO();
        review.setResult(1);
        admissionService.review(app.getId(), review);

        // 3. 审核通过后自动建档，状态待入住
        AdmissionApplication updated = admissionMapper.selectById(app.getId());
        assertEquals(1, updated.getStatus(), "审核后状态应为已通过");
        assertNotNull(updated.getElderId(), "审核通过应回填 elderId");
        Elder elder = elderMapper.selectById(updated.getElderId());
        assertNotNull(elder, "应自动建立老人档案");
        assertEquals("集成测试老人", elder.getName());
        assertEquals(0, elder.getStatus(), "建档后老人状态应为待入住");
        createdElderId = elder.getId();

        // 4. 重复审核应被拒绝
        AdmissionReviewDTO again = new AdmissionReviewDTO();
        again.setResult(1);
        assertThrows(BusinessException.class, () -> admissionService.review(app.getId(), again),
                "同一申请不能重复审核");
    }

    @Test
    @Order(2)
    void testFullFlow_assignAndReleaseBed() {
        assertNotNull(createdElderId, "依赖上一步：已建立老人档案");

        // 造一张空闲床位
        Bed bed = new Bed();
        bed.setRoomId(1L);
        bed.setBedNo("测试床");
        bed.setStatus(0);
        bedMapper.insert(bed);
        createdBedId = bed.getId();

        // 1. 分配床位
        roomBedService.assignBed(createdElderId, createdBedId);
        Bed assigned = bedMapper.selectById(createdBedId);
        assertEquals(1, assigned.getStatus(), "分配后床位应占用");
        assertEquals(createdElderId, assigned.getElderId());
        Elder elder = elderMapper.selectById(createdElderId);
        assertEquals(1, elder.getStatus(), "分配后老人应在住");

        // 2. 同一张床再分配给他人应被拒绝
        Elder other = new Elder();
        other.setName("另一个老人");
        other.setGender(1);
        other.setStatus(0);
        elderMapper.insert(other);
        assertThrows(BusinessException.class,
                () -> roomBedService.assignBed(other.getId(), createdBedId),
                "已占用床位不能重复分配");
        // 清理
        elderMapper.deleteById(other.getId());

        // 3. 退住释放床位
        elderService.changeStatus(createdElderId, 3);
        Bed released = bedMapper.selectById(createdBedId);
        assertEquals(0, released.getStatus(), "退住后床位应空闲");
        assertNull(released.getElderId(), "退住后床位应无老人");
        Elder exited = elderMapper.selectById(createdElderId);
        assertEquals(3, exited.getStatus(), "老人应退住");
    }

    @Test
    @Order(3)
    void testCleanup() {
        // 先删引用 elder 的申请（外键），再删床位、老人
        admissionMapper.delete(new LambdaQueryWrapper<AdmissionApplication>()
                .eq(AdmissionApplication::getElderName, "集成测试老人"));
        if (createdBedId != null) {
            bedMapper.deleteById(createdBedId);
        }
        if (createdElderId != null) {
            elderMapper.deleteById(createdElderId);
        }
        assertTrue(true);
    }
}
