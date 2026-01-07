package com.poetry.forum.service;

import com.poetry.forum.dto.NotificationDTO;
import com.poetry.forum.entity.Notification;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 发送关注通知
     */
    void sendFollowNotification(Long receiverId, Long senderId);

    /**
     * 发送点赞通知
     */
    void sendLikeNotification(Long receiverId, Long senderId, String entityType, Long entityId);

    /**
     * 发送评论通知
     */
    void sendCommentNotification(Long receiverId, Long senderId, String entityType, Long entityId);

    /**
     * 发送成就通知
     */
    void sendAchievementNotification(Long userId, Long achievementId);

    /**
     * 发送系统通知
     */
    void sendSystemNotification(Long receiverId, String title, String content);

    /**
     * 查询用户通知列表
     */
    List<NotificationDTO> getUserNotifications(Long userId, Integer limit);

    /**
     * 获取未读通知数
     */
    Integer getUnreadCount(Long userId);

    /**
     * 标记通知为已读
     */
    void markAsRead(Long notificationId, Long userId);

    /**
     * 标记所有通知为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 发送通知
     */
    void sendNotification(Notification notification);
}
