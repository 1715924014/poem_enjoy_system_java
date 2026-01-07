package com.poetry.forum.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.poetry.forum.common.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 飞花令游戏WebSocket处理器
 */
@Component
@Slf4j
public class GameWebSocketHandler extends TextWebSocketHandler {

    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private static final Map<Long, String> userSessionMap = new ConcurrentHashMap<>();
    private static final Map<Long, java.util.Set<String>> gameSessionMap = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从握手拦截器设置的attributes中获取userId
        Long userId = (Long) session.getAttributes().get("userId");

        log.info("WebSocket连接建立: sessionId={}, userId={}", session.getId(), userId);

        // 保存session
        sessions.put(session.getId(), session);

        // 建立userId和sessionId的映射
        if (userId != null) {
            userSessionMap.put(userId, session.getId());
        }

        // 发送连接成功消息
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("userId", userId);
        data.put("message", "连接成功");
        sendMessage(session, createMessage("CONNECTED", data, null));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();

        // 从session attributes获取userId
        Long userId = (Long) session.getAttributes().get("userId");

        log.info("收到WebSocket消息: sessionId={}, userId={}, message={}",
                session.getId(), userId, payload);

        try {
            Map<String, Object> data = objectMapper.readValue(payload, Map.class);
            String type = (String) data.get("type");

            switch (type) {
                case "AUTH":
                    // 已经在握手时认证，这里可以简化
                    handleAuth(session, data, userId);
                    break;

                case "HEARTBEAT":
                    handleHeartbeat(session);
                    break;

                case "JOIN_GAME":
                    handleJoinGame(session, data, userId);
                    break;

                default:
                    log.warn("未知的消息类型: {}", type);
                    break;
            }
        } catch (Exception e) {
            log.error("处理WebSocket消息失败", e);
            sendMessage(session, createMessage("ERROR", e.getMessage(), null));
        }
    }

    /**
     * 处理认证消息(简化版，因为握手时已认证)
     */
    private void handleAuth(WebSocketSession session, Map<String, Object> data, Long userId) {
        if (userId != null) {
            sendMessage(session, createMessage("AUTH_SUCCESS", "已认证", userId));
            log.info("用户已通过握手认证: userId={}, sessionId={}", userId, session.getId());
        } else {
            sendMessage(session, createMessage("AUTH_FAILED", "认证失败", null));
        }
    }

    /**
     * 处理加入游戏
     */
    private void handleJoinGame(WebSocketSession session, Map<String, Object> data, Long userId) {
        Long gameId = ((Number) data.get("gameId")).longValue();

        if (userId != null) {
            // 添加到游戏会话集合
            gameSessionMap.computeIfAbsent(gameId, k -> ConcurrentHashMap.newKeySet());
            gameSessionMap.get(gameId).add(session.getId());

            sendMessage(session, createMessage("JOIN_GAME_SUCCESS",
                    String.format("用户%d已加入游戏%d", userId, gameId), gameId));

            log.info("用户{}加入游戏{}的WebSocket", userId, gameId);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("WebSocket连接关闭:sessionId={}, status={}", session.getId(), status);

        // 清理session
        sessions.remove(session.getId());

        // 清理用户映射
        userSessionMap.entrySet().removeIf(entry -> entry.getValue().equals(session.getId()));

        // 清理游戏映射
        gameSessionMap.forEach((gameId, sessionSet) -> {
            sessionSet.remove(session.getId());
            if (sessionSet.isEmpty()) {
                // 通知对手离线
                broadcastToGame(gameId, "PLAYER_OFFLINE", "对手已离线");
            }
        });
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket传输错误:sessionId={}", session.getId(), exception);
        session.close();
    }

    /**
     * 处理认证消息
     */
    private void handleAuth(WebSocketSession session, Map<String, Object> data) {
        String token = (String) data.get("token");

        // TODO: 验证token并获取userId
        // Long userId = JwtUtil.parseToken(token);
        // 暂时从UserContext获取(仅用于测试)
        Long userId = UserContext.getUserId();

        if (userId != null) {
            userSessionMap.put(userId, session.getId());
            sendMessage(session, createMessage("AUTH_SUCCESS", "认证成功", userId));
            log.info("用户认证成功:userId={}, sessionId={}", userId, session.getId());
        } else {
            sendMessage(session, createMessage("AUTH_FAILED", "认证失败", null));
        }
    }

    /**
     * 处理心跳消息
     */
    private void handleHeartbeat(WebSocketSession session) {
        sendMessage(session, createMessage("HEARTBEAT_ACK", "心跳响应", null));
    }

    /**
     * 处理加入游戏
     */
    private void handleJoinGame(WebSocketSession session, Map<String, Object> data) {
        Long gameId = ((Number) data.get("gameId")).longValue();
        Long userId = UserContext.getUserId();

        if (userId != null) {
            // 添加到游戏会话集合
            gameSessionMap.computeIfAbsent(gameId, k -> ConcurrentHashMap.newKeySet());
            gameSessionMap.get(gameId).add(session.getId());

            log.info("用户{}加入游戏{}的WebSocket", userId, gameId);
        }
    }

    /**
     * 发送消息给指定用户
     */
    public void sendToUser(Long userId, String type, Object data) {
        String sessionId = userSessionMap.get(userId);
        if (sessionId != null) {
            WebSocketSession session = sessions.get(sessionId);
            if (session != null && session.isOpen()) {
                sendMessage(session, createMessage(type, data, null));
            }
        }
    }

    /**
     * 广播消息给游戏所有玩家
     */
    public void broadcastToGame(Long gameId, String type, Object data) {
        java.util.Set<String> sessionIds = gameSessionMap.get(gameId);
        if (sessionIds != null) {
            String message = createMessage(type, data, gameId);
            sessionIds.forEach(sessionId -> {
                WebSocketSession session = sessions.get(sessionId);
                if (session != null && session.isOpen()) {
                    try {
                        session.sendMessage(new TextMessage(message));
                    } catch (IOException e) {
                        log.error("发送WebSocket消息失败", e);
                    }
                }
            });
        }
    }

    /**
     * 发送消息
     */
    private void sendMessage(WebSocketSession session, String message) {
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(message));
            }
        } catch (IOException e) {
            log.error("发送WebSocket消息失败", e);
        }
    }

    /**
     * 创建消息
     */
    private String createMessage(String type, Object data, Long gameId) {
        try {
            Map<String, Object> message = new java.util.HashMap<>();
            message.put("type", type);
            message.put("data", data);
            message.put("timestamp", System.currentTimeMillis());
            if (gameId != null) {
                message.put("gameId", gameId);
            }
            return objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            log.error("创建WebSocket消息失败", e);
            return "{\"type\":\"ERROR\",\"data\":\"消息创建失败\"}";
        }
    }
}
