package com.poetry.forum.service;

import com.poetry.forum.dto.AchievementDTO;
import com.poetry.forum.entity.UserAchievement;

import java.util.List;

/**
 * 成就服务接口
 */
public interface AchievementService {

    /**
     * 检查并解锁成就(创作类)
     */
    void checkCreationAchievements(Long userId);

    /**
     * 检查并解锁成就(社交类)
     */
    void checkSocialAchievements(Long userId);

    /**
     * 检查并解锁成就(游戏类)
     */
    void checkGameAchievements(Long userId);

    /**
     * 检查并解锁成就(活跃类)
     */
    void checkActivityAchievements(Long userId);

    /**
     * 获取用户成就列表
     */
    List<AchievementDTO> getUserAchievements(Long userId);

    /**
     * 获取所有成就配置
     */
    List<AchievementDTO> getAllAchievements();

    /**
     * 更新成就进度
     */
    void updateProgress(Long userId, Long achievementId, Integer progress);

    /**
     * 解锁成就
     */
    void unlockAchievement(Long userId, Long achievementId);
}
