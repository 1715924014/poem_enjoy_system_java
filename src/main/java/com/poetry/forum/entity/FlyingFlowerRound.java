package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 飞花令游戏回合实体
 */
@Data
@TableName("flying_flower_round")
public class FlyingFlowerRound {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 游戏ID
     */
    private Long gameId;

    /**
     * 回合数
     */
    private Integer roundNumber;

    /**
     * 玩家ID(AI为NULL)
     */
    private Long playerId;

    /**
     * 是否为AI玩家
     */
    private Boolean isAi;

    /**
     * 提交的诗句内容
     */
    private String content;

    /**
     * 诗句是否有效
     */
    private Boolean isValid;

    /**
     * 诗词ID(如果来自诗词库)
     */
    private Long poemId;

    /**
     * 诗词标题
     */
    private String poemTitle;

    /**
     * 诗词作者
     */
    private String poemAuthor;

    /**
     * 诗词朝代
     */
    private String poemDynasty;

    /**
     * 验证失败原因
     */
    private String invalidReason;

    /**
     * 回合耗时(秒)
     */
    private Integer duration;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
