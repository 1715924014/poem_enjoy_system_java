package com.poetry.forum.websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket配置类
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private GameWebSocketHandler gameWebSocketHandler;

    @Autowired
    private WebSocketHandshakeInterceptor handshakeInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册飞花令游戏WebSocket端点
        // 路径要与实际访问路径一致: /api/ws/flying-flower
        registry.addHandler(gameWebSocketHandler, "/api/ws/flying-flower")
                .addInterceptors(handshakeInterceptor)  // 添加握手拦截器
                .setAllowedOriginPatterns("*");  // 允许所有来源(生产环境应该限制)

        // 如果需要SockJS降级支持，可以额外注册一个
        registry.addHandler(gameWebSocketHandler, "/api/ws/flying-flower-sockjs")
                .addInterceptors(handshakeInterceptor)
                .setAllowedOriginPatterns("*")
                .withSockJS();  // 启用SockJS
    }
}