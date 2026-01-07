package com.poetry.forum.controller;

import com.poetry.forum.common.Result;
import com.poetry.forum.common.UserContext;
import com.poetry.forum.dto.NotificationDTO;
import com.poetry.forum.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知Controller
 */
@RestController
@RequestMapping("/notifications")
@Slf4j
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        // TODO: 从JWT token获取
        return UserContext.getUserId();
    }

    @GetMapping
    public Result<List<NotificationDTO>> getNotifications(
            @RequestParam(defaultValue = "50") Integer limit) {
        try {
            Long userId = getCurrentUserId();
            List<NotificationDTO> notifications = notificationService.getUserNotifications(userId, limit);
            return Result.success(notifications);
        } catch (Exception e) {
            log.error("获取通知列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        try {
            Long userId = getCurrentUserId();
            Integer count = notificationService.getUnreadCount(userId);
            return Result.success(count);
        } catch (Exception e) {
            log.error("获取未读通知数失败", e);
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/read")
    public Result<?> markAsRead(
            @PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            notificationService.markAsRead(id, userId);
            return Result.success("标记成功");
        } catch (Exception e) {
            log.error("标记通知已读失败", e);
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/read-all")
    public Result<?> markAllAsRead() {
        try {
            Long userId = getCurrentUserId();
            notificationService.markAllAsRead(userId);
            return Result.success("标记成功");
        } catch (Exception e) {
            log.error("标记所有通知已读失败", e);
            return Result.error(e.getMessage());
        }
    }
}
