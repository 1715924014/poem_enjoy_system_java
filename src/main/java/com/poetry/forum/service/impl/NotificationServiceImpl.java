package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.dto.NotificationDTO;
import com.poetry.forum.entity.Notification;
import com.poetry.forum.entity.User;
import com.poetry.forum.mapper.NotificationMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 通知服务实现类
 */
@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public void sendFollowNotification(Long receiverId, Long senderId) {
        User sender = userMapper.selectById(senderId);
        if (sender == null) {
            return;
        }

        Notification notification = new Notification();
        notification.setReceiverId(receiverId);
        notification.setSenderId(senderId);
        notification.setType("FOLLOW");
        notification.setTitle("新粉丝");
        notification.setContent(sender.getNickname() + "关注了你");
        notification.setEntityType("USER");
        notification.setEntityId(senderId);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());

        sendNotification(notification);
        log.info("发送关注通知: 接收者={}, 发送者={}", receiverId, senderId);
    }

    @Override
    @Transactional
    public void sendLikeNotification(Long receiverId, Long senderId, String entityType, Long entityId) {
        User sender = userMapper.selectById(senderId);
        if (sender == null) {
            return;
        }

        String entityName = getEntityName(entityType);
        String title = "收到点赞";
        String content = sender.getNickname() + "赞了你的" + entityName;

        Notification notification = new Notification();
        notification.setReceiverId(receiverId);
        notification.setSenderId(senderId);
        notification.setType("LIKE");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setEntityType(entityType);
        notification.setEntityId(entityId);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());

        sendNotification(notification);
        log.info("发送点赞通知: 接收者={}, 发送者={}, 实体类型={}, 实体ID={}",
                receiverId, senderId, entityType, entityId);
    }

    @Override
    @Transactional
    public void sendCommentNotification(Long receiverId, Long senderId, String entityType, Long entityId) {
        User sender = userMapper.selectById(senderId);
        if (sender == null) {
            return;
        }

        String entityName = getEntityName(entityType);
        String title = "收到评论";
        String content = sender.getNickname() + "评论了你的" + entityName;

        Notification notification = new Notification();
        notification.setReceiverId(receiverId);
        notification.setSenderId(senderId);
        notification.setType("COMMENT");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setEntityType(entityType);
        notification.setEntityId(entityId);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());

        sendNotification(notification);
        log.info("发送评论通知: 接收者={}, 发送者={}, 实体类型={}, 实体ID={}",
                receiverId, senderId, entityType, entityId);
    }

    @Override
    @Transactional
    public void sendAchievementNotification(Long userId, Long achievementId) {
        String title = "成就解锁";
        String content = "恭喜你解锁了新成就!";

        Notification notification = new Notification();
        notification.setReceiverId(userId);
        notification.setType("ACHIEVEMENT");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setEntityType("ACHIEVEMENT");
        notification.setEntityId(achievementId);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());

        sendNotification(notification);
        log.info("发送成就通知: 用户={}, 成就ID={}", userId, achievementId);
    }

    @Override
    @Transactional
    public void sendSystemNotification(Long receiverId, String title, String content) {
        Notification notification = new Notification();
        notification.setReceiverId(receiverId);
        notification.setType("SYSTEM");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());

        sendNotification(notification);
        log.info("发送系统通知: 接收者={}, 标题={}", receiverId, title);
    }

    @Override
    public List<NotificationDTO> getUserNotifications(Long userId, Integer limit) {
        List<Notification> notifications = notificationMapper.selectByUserId(userId, limit);

        List<NotificationDTO> result = new ArrayList<>();
        for (Notification notification : notifications) {
            NotificationDTO dto = convertToDTO(notification);
            result.add(dto);
        }

        return result;
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        return notificationMapper.countUnread(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        int rows = notificationMapper.markAsRead(notificationId, userId);
        if (rows > 0) {
            log.info("标记通知已读: ID={}, 用户={}", notificationId, userId);
        }
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        int rows = notificationMapper.markAllAsRead(userId);
        log.info("标记所有通知已读: 用户={}, 影响行数={}", userId, rows);
    }

    @Override
    @Transactional
    public void sendNotification(Notification notification) {
        notificationMapper.insert(notification);
    }

    /**
     * 获取实体名称
     */
    private String getEntityName(String entityType) {
        switch (entityType) {
            case "WORK":
                return "作品";
            case "POST":
                return "帖子";
            case "COMMENT":
                return "评论";
            default:
                return "内容";
        }
    }

    /**
     * 转换为DTO
     */
    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        BeanUtils.copyProperties(notification, dto);

        // 如果有发送者,查询发送者信息
        if (notification.getSenderId() != null) {
            User sender = userMapper.selectById(notification.getSenderId());
            if (sender != null) {
                dto.setSenderName(sender.getNickname());
                dto.setSenderAvatar(sender.getAvatarUrl());
            }
        }

        return dto;
    }
}
