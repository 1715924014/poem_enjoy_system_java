package com.poetry.forum.service;

import com.poetry.forum.entity.UserActivity;

import java.util.List;

/**
 * 用户动态服务接口
 */
public interface UserActivityService {

    /**
     * 记录动态
     */
    void recordActivity(Long userId, String activityType, String entityType, Long entityId, String entityTitle);

    /**
     * 记录动态(无实体标题)
     */
    void recordActivity(Long userId, String activityType, String entityType, Long entityId);

    /**
     * 查询用户动态
     */
    List<UserActivity> getUserActivities(Long userId, Integer limit);

    /**
     * 查询全站动态
     */
    List<UserActivity> getRecentActivities(Integer limit);

    /**
     * 按类型查询动态
     */
    List<UserActivity> getActivitiesByType(String activityType, Integer limit);
}
