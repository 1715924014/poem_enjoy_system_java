package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户成就实体类
 */
@Data
@TableName("user_achievement")
public class UserAchievement {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 成就配置ID
     */
    private Long achievementId;

    /**
     * 当前进度值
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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
