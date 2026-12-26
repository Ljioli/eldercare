package com.eldercare.controller;

import com.eldercare.common.RequireRole;
import com.eldercare.common.RoleConstants;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 权限注解静态校验测试
 * <p>确保模块2接口的角色限制正确标注，防止"仅前端隐藏菜单、后端未校验"。</p>
 */
class PermissionAnnotationTest {

    @Test
    void elderController_requiresAdmin() {
        RequireRole ann = ElderController.class.getAnnotation(RequireRole.class);
        assertNotNull(ann, "老人档案接口必须限制管理员");
        assertArrayEquals(new int[]{RoleConstants.ADMIN}, ann.value());
    }

    @Test
    void roomBedController_requiresAdmin() {
        RequireRole ann = RoomBedController.class.getAnnotation(RequireRole.class);
        assertNotNull(ann, "房间床位接口必须限制管理员");
        assertArrayEquals(new int[]{RoleConstants.ADMIN}, ann.value());
    }

    @Test
    void admissionApply_requiresFamily() throws NoSuchMethodException {
        Method m = AdmissionController.class.getMethod("apply", com.eldercare.dto.AdmissionApplyDTO.class);
        RequireRole ann = m.getAnnotation(RequireRole.class);
        assertNotNull(ann, "提交入住申请必须限制家属");
        assertArrayEquals(new int[]{RoleConstants.FAMILY}, ann.value());
    }

    @Test
    void admissionMy_requiresFamily() throws NoSuchMethodException {
        Method m = AdmissionController.class.getMethod("myApplications", long.class, long.class, Integer.class);
        RequireRole ann = m.getAnnotation(RequireRole.class);
        assertNotNull(ann, "我的申请必须限制家属");
        assertArrayEquals(new int[]{RoleConstants.FAMILY}, ann.value());
    }

    @Test
    void admissionReview_requiresAdmin() throws NoSuchMethodException {
        Method m = AdmissionController.class.getMethod("review", Long.class,
                com.eldercare.dto.AdmissionReviewDTO.class);
        RequireRole ann = m.getAnnotation(RequireRole.class);
        assertNotNull(ann, "审核入住申请必须限制管理员");
        assertArrayEquals(new int[]{RoleConstants.ADMIN}, ann.value());
    }

    @Test
    void admissionAllList_requiresAdmin() throws NoSuchMethodException {
        Method m = AdmissionController.class.getMethod("allApplications",
                long.class, long.class, Integer.class, String.class);
        RequireRole ann = m.getAnnotation(RequireRole.class);
        assertNotNull(ann, "全部申请列表必须限制管理员");
        assertArrayEquals(new int[]{RoleConstants.ADMIN}, ann.value());
    }
}
