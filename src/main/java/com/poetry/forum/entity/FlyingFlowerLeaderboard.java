package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 飞花令排行榜实体
 */
@Data
@TableName("flying_flower_leaderboard")
public class FlyingFlowerLeaderboard implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 周期类型(daily/weekly/monthly/all)
     */
    @TableField("period")
    private String period;

    /**
     * 周期键(用于唯一标识一个周期,如2025-01-01,2025-01等)
     */
    @TableField("period_key")
    private String periodKey;

    /**
     * 胜利场次
     */
    @TableField("wins")
    private Integer wins;

    /**
     * 失败场次
     */
    @TableField("losses")
    private Integer losses;

    /**
     * 最高回合数
     */
    @TableField("max_rounds")
    private Integer maxRounds;

    /**
     * 总回合数
     */
    @TableField("total_rounds")
    private Integer totalRounds;

    /**
     * 排名
     */
    @TableField("`rank`")
    private Integer rank;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
