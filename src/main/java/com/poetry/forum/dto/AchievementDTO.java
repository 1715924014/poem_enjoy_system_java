package com.poetry.forum.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成就DTO
 */
@Data
public class AchievementDTO {

    /**
     * 成就ID
     */
    private Long id;

    /**
     * 成就名称
     */
    private String name;

    /**
     * 成就描述
     */
    private String description;

    /**
     * 成就类型
     */
    private String type;

    /**
     * 目标值
     */
    private Integer targetValue;

    /**
     * 奖励积分
     */
    private Integer rewardPoints;

    /**
     * 图标URL
     */
    private String iconUrl;

    /**
     * 当前进度
     */
    private Integer progress;

    /**
     * 是否已解锁
     */
    private Boolean isUnlocked;

    /**
     * 解锁时间
     */
    private LocalDateTime unlockedAt;
}
