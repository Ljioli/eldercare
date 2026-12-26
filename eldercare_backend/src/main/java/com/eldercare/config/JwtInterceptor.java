package com.eldercare.config;

import com.eldercare.common.BusinessException;
import com.eldercare.common.RequireRole;
import com.eldercare.common.ResultCode;
import com.eldercare.common.UserContext;
import com.eldercare.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * JWT 拦截器
 * <p>职责：</p>
 * <ul>
 *     <li>认证：除白名单外，校验 Authorization: Bearer token，无效/过期返回 401</li>
 *     <li>鉴权：读取 {@link RequireRole} 注解，校验当前用户角色，无权限返回 403</li>
 * </ul>
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        // 放行非接口处理（静态资源等）
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 1. 解析 token（白名单已在拦截器注册时排除）
        String token = resolveToken(request);
        if (token == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        Long userId = claims.get("userId") == null ? null : Long.valueOf(claims.get("userId").toString());
        String username = claims.get("username") == null ? null : claims.get("username").toString();
        Integer role = claims.get("role") == null ? null : Integer.valueOf(claims.get("role").toString());

        // 填充用户上下文
        UserContext.set(userId, username, role);

        // 2. 角色校验
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null) {
            int[] allowed = requireRole.value();
            boolean granted = role != null && Arrays.stream(allowed).anyMatch(r -> r == role);
            if (!granted) {
                throw new BusinessException(ResultCode.FORBIDDEN);
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,
                                @NonNull HttpServletResponse response,
                                @NonNull Object handler,
                                Exception ex) {
        // 清理线程上下文，避免内存泄漏
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
