package com.poetry.forum.service.impl;

import com.poetry.forum.entity.UserActivity;
import com.poetry.forum.mapper.UserActivityMapper;
import com.poetry.forum.service.UserActivityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户动态服务实现类
 */
@Service
@Slf4j
public class UserActivityServiceImpl implements UserActivityService {

    @Autowired
    private UserActivityMapper userActivityMapper;

    @Override
    @Transactional
    public void recordActivity(Long userId, String activityType, String entityType, Long entityId, String entityTitle) {
        UserActivity activity = new UserActivity();
        activity.setUserId(userId);
        activity.setActivityType(activityType);
        activity.setEntityType(entityType);
        activity.setEntityId(entityId);
        activity.setEntityTitle(entityTitle);
        activity.setCreatedAt(LocalDateTime.now());

        userActivityMapper.insert(activity);
        log.info("记录动态: 用户={}, 类型={}, 实体={}, 实体ID={}",
                userId, activityType, entityType, entityId);
    }

    @Override
    @Transactional
    public void recordActivity(Long userId, String activityType, String entityType, Long entityId) {
        recordActivity(userId, activityType, entityType, entityId, null);
    }

    @Override
    public List<UserActivity> getUserActivities(Long userId, Integer limit) {
        return userActivityMapper.selectByUserId(userId, limit);
    }

    @Override
    public List<UserActivity> getRecentActivities(Integer limit) {
        return userActivityMapper.selectRecent(limit);
    }

    @Override
    public List<UserActivity> getActivitiesByType(String activityType, Integer limit) {
        return userActivityMapper.selectByType(activityType, limit);
    }
}
