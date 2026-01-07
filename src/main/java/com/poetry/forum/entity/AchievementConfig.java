package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成就配置实体类
 */
@Data
@TableName("achievement_config")
public class AchievementConfig {

    @TableId(type = IdType.AUTO)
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
     * 成就类型: CREATION(创作), SOCIAL(社交), GAME(游戏), ACTIVITY(活跃)
     */
    private String type;

    /**
     * 达成条件(目标值)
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
     * 排序顺序
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Boolean isEnabled;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
