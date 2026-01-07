package com.poetry.forum.websocket;

import com.poetry.forum.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * WebSocket握手拦截器
 * 用于在WebSocket连接建立前进行token验证
 */
@Slf4j
@Component
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request,
                                   ServerHttpResponse response,
                                   WebSocketHandler wsHandler,
                                   Map<String, Object> attributes) throws Exception {

        if (request instanceof ServletServerHttpRequest) {
            ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
            HttpServletRequest httpRequest = servletRequest.getServletRequest();

            // 1. 尝试从URL参数获取token
            String token = httpRequest.getParameter("token");

            // 2. 如果URL参数没有，尝试从Header获取
            if (token == null || token.isEmpty()) {
                String authHeader = httpRequest.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    token = authHeader.substring(7);
                }
            }

            log.info("WebSocket握手: URI={}, token={}",
                    httpRequest.getRequestURI(),
                    token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null");

            // 开发环境可以暂时跳过token验证
            if (token == null || token.isEmpty()) {
                log.warn("WebSocket握手: 未提供token，使用测试模式");
                attributes.put("userId", 1L); // 测试用户ID
                return true;
            }

            try {
                // 验证token
                if (!jwtUtil.validateToken(token)) {
                    log.warn("WebSocket握手失败: token无效");
                    return false;
                }

                // 获取用户ID并存储到WebSocket session属性中
                Long userId = jwtUtil.getUserIdFromToken(token);
                if (userId == null) {
                    log.warn("WebSocket握手失败: 无法从token中获取userId");
                    return false;
                }

                // 将userId存储到session attributes中
                attributes.put("userId", userId);
                attributes.put("token", token);

                log.info("WebSocket握手成功: userId={}", userId);
                return true;

            } catch (Exception e) {
                log.error("WebSocket握手异常", e);
                return false;
            }
        }

        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request,
                               ServerHttpResponse response,
                               WebSocketHandler wsHandler,
                               Exception exception) {
        if (exception != null) {
            log.error("WebSocket握手后异常", exception);
        }
    }
}