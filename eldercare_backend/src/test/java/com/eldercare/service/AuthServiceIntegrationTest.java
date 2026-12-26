package com.eldercare.service;

import com.eldercare.common.BusinessException;
import com.eldercare.dto.LoginDTO;
import com.eldercare.vo.LoginVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 登录服务集成测试（依赖真实 MySQL 数据库）
 * <p>验证：正确登录返回 token 与用户信息、错误密码拒绝、账号不存在拒绝。</p>
 * <p>运行需设置环境变量 DB_PASSWORD 与 JWT_SECRET。</p>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "jwt.secret=integration-test-secret-key-at-least-32-bytes-long",
        "jwt.expire=3600000"
})
class AuthServiceIntegrationTest {

    @Autowired
    private AuthService authService;

    @Test
    void testLoginSuccess_returnsTokenAndUserInfo() {
        LoginDTO dto = new LoginDTO();
        dto.setUsername("admin");
        dto.setPassword("123456");

        LoginVO vo = authService.login(dto, "127.0.0.1");

        assertNotNull(vo.getToken(), "登录成功应返回 token");
        assertEquals("admin", vo.getUsername());
        assertEquals(0, vo.getRole());
        assertEquals("管理员", vo.getRoleName());
    }

    @Test
    void testLoginWrongPassword_rejected() {
        LoginDTO dto = new LoginDTO();
        dto.setUsername("admin");
        dto.setPassword("wrongpass");

        assertThrows(BusinessException.class, () -> authService.login(dto, "127.0.0.1"));
    }

    @Test
    void testLoginNonExistUser_rejected() {
        LoginDTO dto = new LoginDTO();
        dto.setUsername("nouser");
        dto.setPassword("123456");

        assertThrows(BusinessException.class, () -> authService.login(dto, "127.0.0.1"));
    }
}
