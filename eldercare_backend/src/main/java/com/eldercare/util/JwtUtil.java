package com.eldercare.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * <p>本模块仅提供签发与解析能力，不实现完整登录流程。</p>
 * <p>签名密钥通过配置项 {@code jwt.secret} 注入（来自 application.yml 或环境变量），
 *    代码中不保留任何真实密钥。</p>
 */
@Component
public class JwtUtil {

    /** 签名密钥（至少 32 字节），由配置注入 */
    @Value("${jwt.secret}")
    private String secret;

    /** token 有效期（毫秒），默认 24 小时，由配置注入 */
    @Value("${jwt.expire:86400000}")
    private long expire;

    /** 签发者 */
    @Value("${jwt.issuer:eldercare}")
    private String issuer;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 token
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param role     角色
     * @return token 字符串
     */
    public String generateToken(Long userId, String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);
        Date now = new Date();
        return Jwts.builder()
                .claims(claims)
                .issuer(issuer)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expire))
                .signWith(getKey())
                .compact();
    }

    /**
     * 解析 token，返回 Claims；无效或过期抛异常
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 获取用户ID
     */
    public Long getUserId(String token) {
        Object v = parseToken(token).get("userId");
        return v == null ? null : Long.valueOf(v.toString());
    }

    /**
     * 获取用户名
     */
    public String getUsername(String token) {
        Object v = parseToken(token).get("username");
        return v == null ? null : v.toString();
    }

    /**
     * 获取角色
     */
    public String getRole(String token) {
        Object v = parseToken(token).get("role");
        return v == null ? null : v.toString();
    }
}
