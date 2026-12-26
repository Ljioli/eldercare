package com.eldercare.config;

import com.eldercare.common.BusinessException;
import com.eldercare.common.RequireRole;
import com.eldercare.common.ResultCode;
import com.eldercare.common.RoleConstants;
import com.eldercare.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.method.HandlerMethod;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * JWT 拦截器单元测试
 * <p>验证：无 token 返回 401、家属 token 访问管理员接口返回 403、管理员放行。</p>
 */
class JwtInterceptorTest {

    private JwtUtil jwtUtil;
    private JwtInterceptor interceptor;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "unit-test-secret-key-at-least-32-bytes-long-123456");
        ReflectionTestUtils.setField(jwtUtil, "expire", 3600000L);
        ReflectionTestUtils.setField(jwtUtil, "issuer", "eldercare");
        interceptor = new JwtInterceptor(jwtUtil);
    }

    private HttpServletRequest requestWithToken(String token) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("Authorization")).thenReturn(token == null ? null : "Bearer " + token);
        return request;
    }

    private HandlerMethod handlerRequiringAdmin() throws Exception {
        return new HandlerMethod(new Object() {
            @RequireRole(RoleConstants.ADMIN)
            public void adminOnly() {
            }
        }, "adminOnly");
    }

    @Test
    void testNoToken_throws401() throws Exception {
        HttpServletRequest request = requestWithToken(null);
        HandlerMethod handler = handlerRequiringAdmin();
        BusinessException ex = assertThrows(BusinessException.class,
                () -> interceptor.preHandle(request, mock(HttpServletResponse.class), handler));
        assertEquals(ResultCode.UNAUTHORIZED.getCode(), ex.getCode());
    }

    @Test
    void testFamilyToken_onAdminApi_throws403() throws Exception {
        String token = jwtUtil.generateToken(2L, "family01", "1");
        HttpServletRequest request = requestWithToken(token);
        HandlerMethod handler = handlerRequiringAdmin();
        BusinessException ex = assertThrows(BusinessException.class,
                () -> interceptor.preHandle(request, mock(HttpServletResponse.class), handler));
        assertEquals(ResultCode.FORBIDDEN.getCode(), ex.getCode());
    }

    @Test
    void testAdminToken_onAdminApi_allowed() throws Exception {
        String token = jwtUtil.generateToken(1L, "admin", "0");
        HttpServletRequest request = requestWithToken(token);
        HandlerMethod handler = handlerRequiringAdmin();
        boolean result = interceptor.preHandle(request, mock(HttpServletResponse.class), handler);
        assertTrue(result);
    }
}
