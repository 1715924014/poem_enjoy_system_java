package com.poetry.forum.security;

import com.poetry.forum.common.Constants;
import com.poetry.forum.common.RedisUtil;
import com.poetry.forum.common.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 认证过滤器
 * 拦截请求,验证 JWT Token
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 白名单路径(不需要登录验证)
     */
    private static final String[] WHITE_LIST = {
            "/api/auth",           // 认证相关接口
            "/api/test",           // 测试接口
            "/api/auth/sms/send",  // 发送短信
            "/api/auth/phone/login", // 手机号登录
            "/api/ws",              // WebSocket连接(通过握手协议中的token认证)
            "/api/poems/**"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // 检查是否在白名单中
            if (isWhiteList(request.getRequestURI())) {
                filterChain.doFilter(request, response);
                return;
            }

            // 从请求头中获取 Token
            String authHeader = request.getHeader(Constants.TOKEN_HEADER);
            log.info("JWT过滤器: uri={}, authHeader={}", request.getRequestURI(),
                    authHeader != null ? authHeader.substring(0, Math.min(20, authHeader.length())) : "null");

            // 判断 Token 是否存在且格式正确
            if (authHeader != null && authHeader.startsWith(Constants.TOKEN_PREFIX)) {
                String token = authHeader.substring(Constants.TOKEN_PREFIX.length());

                try {
                    // 1. 验证 Token
                    if (!jwtUtil.validateToken(token)) {
                        log.warn("Token无效: {}", token.substring(0, Math.min(20, token.length())));
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\"}");
                        return;
                    }

                    // 2. 检查黑名单
                    if (redisUtil.hasKey(Constants.REDIS_KEY_PREFIX + "token:blacklist:" + token)) {
                        log.warn("Token已失效(黑名单): {}", token.substring(0, Math.min(20, token.length())));
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"code\":401,\"message\":\"Token已失效\"}");
                        return;
                    }

                    // 3. 从 Token 中获取用户ID
                    Long userId = jwtUtil.getUserIdFromToken(token);
                    log.info("从Token中提取用户ID: userId={}", userId);
                    if (userId != null) {
                        // 将用户ID存储到ThreadLocal
                        UserContext.setUserId(userId);
                        // 同时存储到请求属性中
                        request.setAttribute("userId", userId);
                        log.info("用户ID已设置到UserContext: userId={}", UserContext.getUserId());
                    } else {
                        log.warn("无法从Token中提取用户ID");
                    }

                } catch (Exception e) {
                    log.error("Token验证失败", e);
                }
            }

            // 继续执行后续过滤器
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.error("JWT过滤器异常", e);
        } finally {
            // 清除ThreadLocal,防止内存泄漏
            UserContext.clear();
        }
    }

    /**
     * 检查是否在白名单中
     *
     * @param uri 请求URI
     * @return true-在白名单 false-不在白名单
     */
    private boolean isWhiteList(String uri) {
        for (String whitePath : WHITE_LIST) {
            if (uri.startsWith(whitePath)) {
                return true;
            }
        }
        return false;
    }
}