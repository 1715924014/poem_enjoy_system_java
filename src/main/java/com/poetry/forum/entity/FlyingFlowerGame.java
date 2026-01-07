package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 飞花令游戏实体
 */
@Data
@TableName("flying_flower_game")
public class FlyingFlowerGame {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 游戏模式: ai=人机对战, pvp=玩家对战
     */
    private String mode;

    /**
     * 游戏状态: waiting=等待玩家, playing=进行中, finished=已结束
     */
    private String status;

    /**
     * 关键字(单个汉字)
     */
    private String keyword;

    /**
     * 房间号(PVP模式使用, AI模式为NULL)
     */
    private String roomCode;

    /**
     * 当前回合数(从1开始)
     */
    private Integer currentRound;

    /**
     * 当前出招玩家ID(如果是AI回合则为NULL)
     */
    private Long currentPlayerId;

    /**
     * 获胜者ID
     */
    private Long winnerId;

    /**
     * 结束原因: invalid_poem=诗句无效, timeout=超时, resign=认输, max_rounds=达到最大回合数
     */
    private String finishReason;

    /**
     * 游戏开始时间
     */
    private LocalDateTime startedAt;

    /**
     * 游戏结束时间
     */
    private LocalDateTime finishedAt;

    /**
     * 最后操作时间(用于超时判定)
     */
    private LocalDateTime lastActionTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
