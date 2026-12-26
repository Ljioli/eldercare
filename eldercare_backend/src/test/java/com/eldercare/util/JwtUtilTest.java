package com.eldercare.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * JWT 工具类单元测试
 * <p>覆盖：token 生成、解析、用户ID/用户名/角色往返。</p>
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // 手动注入配置项（单测无 Spring 上下文）
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "unit-test-secret-key-at-least-32-bytes-long-123456");
        ReflectionTestUtils.setField(jwtUtil, "expire", 3600000L);
        ReflectionTestUtils.setField(jwtUtil, "issuer", "eldercare");
    }

    @Test
    void testGenerateAndParseToken_roundTrip() {
        String token = jwtUtil.generateToken(1L, "admin", "0");
        assertNotNull(token);

        Claims claims = jwtUtil.parseToken(token);
        assertEquals(1L, Long.valueOf(claims.get("userId").toString()));
        assertEquals("admin", claims.get("username"));
        assertEquals("0", claims.get("role"));
    }

    @Test
    void testGetUserId() {
        String token = jwtUtil.generateToken(5L, "caregiver01", "2");
        assertEquals(5L, jwtUtil.getUserId(token));
        assertEquals("caregiver01", jwtUtil.getUsername(token));
        assertEquals("2", jwtUtil.getRole(token));
    }
}
