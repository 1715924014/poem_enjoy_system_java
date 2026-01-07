package com.poetry.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.poetry.forum.dto.AchievementDTO;
import com.poetry.forum.entity.AchievementConfig;
import com.poetry.forum.entity.User;
import com.poetry.forum.entity.UserAchievement;
import com.poetry.forum.mapper.AchievementConfigMapper;
import com.poetry.forum.mapper.UserAchievementMapper;
import com.poetry.forum.mapper.UserMapper;
import com.poetry.forum.service.AchievementService;
import com.poetry.forum.service.NotificationService;
import com.poetry.forum.service.UserStatsUpdateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 成就服务实现类
 */
@Service
@Slf4j
public class AchievementServiceImpl implements AchievementService {

    @Autowired
    private UserAchievementMapper userAchievementMapper;

    @Autowired
    private AchievementConfigMapper achievementConfigMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatsUpdateService userStatsUpdateService;

    @Autowired
    private NotificationService notificationService;

    @Override
    public void checkCreationAchievements(Long userId) {
        log.info("检查用户{}的创作成就", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }

        // 查询所有创作类成就
        List<AchievementConfig> achievements = achievementConfigMapper.selectByType("CREATION");

        for (AchievementConfig achievement : achievements) {
            int currentProgress = 0;

            // 根据成就名称判断检查项
            if (achievement.getName().contains("作品")) {
                currentProgress = user.getWorksCount();
            } else if (achievement.getName().contains("帖子")) {
                currentProgress = user.getPostsCount();
            } else if (achievement.getName().contains("词牌")) {
                // TODO: 统计使用词牌数
                currentProgress = 0;
            }

            // 更新进度并检查是否解锁
            updateProgress(userId, achievement.getId(), currentProgress);

            if (currentProgress >= achievement.getTargetValue()) {
                unlockAchievement(userId, achievement.getId());
            }
        }
    }

    @Override
    public void checkSocialAchievements(Long userId) {
        log.info("检查用户{}的社交成就", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }

        List<AchievementConfig> achievements = achievementConfigMapper.selectByType("SOCIAL");

        for (AchievementConfig achievement : achievements) {
            int currentProgress = 0;

            if (achievement.getName().contains("关注")) {
                currentProgress = user.getFollowingCount();
            } else if (achievement.getName().contains("粉丝")) {
                currentProgress = user.getFollowersCount();
            } else if (achievement.getName().contains("点赞")) {
                currentProgress = user.getLikesCount();
            } else if (achievement.getName().contains("评论")) {
                currentProgress = user.getCommentsCount();
            }

            updateProgress(userId, achievement.getId(), currentProgress);

            if (currentProgress >= achievement.getTargetValue()) {
                unlockAchievement(userId, achievement.getId());
            }
        }
    }

    @Override
    public void checkGameAchievements(Long userId) {
        log.info("检查用户{}的游戏成就", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }

        List<AchievementConfig> achievements = achievementConfigMapper.selectByType("GAME");

        for (AchievementConfig achievement : achievements) {
            int currentProgress = 0;

            if (achievement.getName().contains("游戏")) {
                currentProgress = user.getGamesCount();
            } else if (achievement.getName().contains("飞花令")) {
                // TODO: 统计飞花令游戏数
                currentProgress = user.getGamesCount();
            }

            updateProgress(userId, achievement.getId(), currentProgress);

            if (currentProgress >= achievement.getTargetValue()) {
                unlockAchievement(userId, achievement.getId());
            }
        }
    }

    @Override
    public void checkActivityAchievements(Long userId) {
        log.info("检查用户{}的活跃成就", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }

        List<AchievementConfig> achievements = achievementConfigMapper.selectByType("ACTIVITY");

        for (AchievementConfig achievement : achievements) {
            int currentProgress = 0;

            if (achievement.getName().contains("连续登录")) {
                currentProgress = user.getLoginStreak();
            } else if (achievement.getName().contains("积分")) {
                currentProgress = user.getPoints();
            } else if (achievement.getName().contains("等级")) {
                currentProgress = user.getLevel();
            }

            updateProgress(userId, achievement.getId(), currentProgress);

            if (currentProgress >= achievement.getTargetValue()) {
                unlockAchievement(userId, achievement.getId());
            }
        }
    }

    @Override
    public List<AchievementDTO> getUserAchievements(Long userId) {
        // 1. 获取用户的所有成就记录
        List<UserAchievement> userAchievements = userAchievementMapper.selectByUserId(userId);

        // 2. 获取所有启用的成就配置
        List<AchievementConfig> allConfigs = achievementConfigMapper.selectEnabled();
        Map<Long, AchievementConfig> configMap = allConfigs.stream()
                .collect(Collectors.toMap(AchievementConfig::getId, c -> c));

        // 3. 构建返回列表
        List<AchievementDTO> result = new ArrayList<>();

        // 3.1 添加用户已获得的成就
        for (UserAchievement ua : userAchievements) {
            AchievementConfig config = configMap.get(ua.getAchievementId());
            if (config != null) {
                AchievementDTO dto = convertToDTO(config, ua);
                result.add(dto);
                configMap.remove(ua.getAchievementId());
            }
        }

        // 3.2 添加用户未获得的成就(进度为0)
        for (AchievementConfig config : configMap.values()) {
            AchievementDTO dto = new AchievementDTO();
            BeanUtils.copyProperties(config, dto);
            dto.setProgress(0);
            dto.setIsUnlocked(false);
            result.add(dto);
        }

        return result;
    }

    @Override
    public List<AchievementDTO> getAllAchievements() {
        List<AchievementConfig> configs = achievementConfigMapper.selectEnabled();
        return configs.stream()
                .map(config -> {
                    AchievementDTO dto = new AchievementDTO();
                    BeanUtils.copyProperties(config, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateProgress(Long userId, Long achievementId, Integer progress) {
        // 查询用户成就记录
        UserAchievement userAchievement = userAchievementMapper.selectByUserAndAchievement(userId, achievementId);

        if (userAchievement == null) {
            // 如果不存在记录,创建新记录
            userAchievement = new UserAchievement();
            userAchievement.setUserId(userId);
            userAchievement.setAchievementId(achievementId);
            userAchievement.setProgress(progress);
            userAchievement.setIsUnlocked(false);
            userAchievement.setCreatedAt(LocalDateTime.now());
            userAchievement.setUpdatedAt(LocalDateTime.now());

            userAchievementMapper.insert(userAchievement);
        } else {
            // 如果已解锁,不再更新
            if (userAchievement.getIsUnlocked()) {
                return;
            }

            // 更新进度
            userAchievement.setProgress(progress);
            userAchievement.setUpdatedAt(LocalDateTime.now());

            userAchievementMapper.updateById(userAchievement);
        }

        log.debug("更新成就进度: 用户={}, 成就={}, 进度={}", userId, achievementId, progress);
    }

    @Override
    @Transactional
    public void unlockAchievement(Long userId, Long achievementId) {
        // 查询用户成就记录
        UserAchievement userAchievement = userAchievementMapper.selectByUserAndAchievement(userId, achievementId);

        if (userAchievement == null) {
            log.warn("用户成就记录不存在: userId={}, achievementId={}", userId, achievementId);
            return;
        }

        // 如果已解锁,直接返回
        if (userAchievement.getIsUnlocked()) {
            return;
        }

        // 查询成就配置
        AchievementConfig config = achievementConfigMapper.selectById(achievementId);
        if (config == null) {
            log.warn("成就配置不存在: achievementId={}", achievementId);
            return;
        }

        // 解锁成就
        userAchievement.setIsUnlocked(true);
        userAchievement.setUnlockedAt(LocalDateTime.now());
        userAchievement.setUpdatedAt(LocalDateTime.now());

        userAchievementMapper.updateById(userAchievement);

        // 奖励积分
        userStatsUpdateService.updatePoints(userId, config.getRewardPoints());
        userStatsUpdateService.incrementAchievementsCount(userId);

        // 发送成就通知
        notificationService.sendAchievementNotification(userId, achievementId);

        log.info("解锁成就: userId={}, achievementId={}, name={}", userId, achievementId, config.getName());
    }

    /**
     * 转换为DTO
     */
    private AchievementDTO convertToDTO(AchievementConfig config, UserAchievement userAchievement) {
        AchievementDTO dto = new AchievementDTO();
        BeanUtils.copyProperties(config, dto);
        dto.setProgress(userAchievement.getProgress());
        dto.setIsUnlocked(userAchievement.getIsUnlocked());
        dto.setUnlockedAt(userAchievement.getUnlockedAt());
        return dto;
    }
}
