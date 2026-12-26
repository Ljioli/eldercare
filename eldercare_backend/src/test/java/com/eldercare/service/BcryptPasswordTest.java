package com.eldercare.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * BCrypt 密码校验单元测试
 * <p>验证演示账号的密码哈希与明文密码的匹配关系（登录校验核心逻辑）。</p>
 */
class BcryptPasswordTest {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // 演示数据中 sys_user 使用的 BCrypt 哈希（密码 123456）
    private static final String DEMO_HASH =
            "$2a$10$CmO6EvHMsnwEowk1P0O.s.aKajbBjs9ERgg55VpPVDG120gxqeZ0W";

    @Test
    void testCorrectPasswordMatches() {
        assertTrue(encoder.matches("123456", DEMO_HASH), "正确密码应匹配成功");
    }

    @Test
    void testWrongPasswordNotMatches() {
        assertFalse(encoder.matches("wrongpass", DEMO_HASH), "错误密码应匹配失败");
    }

    @Test
    void testEncodeThenMatch_roundTrip() {
        String encoded = encoder.encode("abc123");
        assertTrue(encoder.matches("abc123", encoded));
        assertFalse(encoder.matches("abc124", encoded));
    }
}
