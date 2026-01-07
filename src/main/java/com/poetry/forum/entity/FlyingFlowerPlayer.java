package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 飞花令游戏玩家实体
 */
@Data
@TableName("flying_flower_player")
public class FlyingFlowerPlayer {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 游戏ID
     */
    private Long gameId;

    /**
     * 用户ID(AI玩家为NULL)
     */
    private Long userId;

    /**
     * 是否为AI玩家
     */
    private Boolean isAi;

    /**
     * 出招顺序(0或1, 0先手)
     */
    private Integer turnOrder;

    /**
     * 胜利场次
     */
    private Integer wins;

    /**
     * 失败场次
     */
    private Integer losses;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
