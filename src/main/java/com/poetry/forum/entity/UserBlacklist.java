package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户黑名单实体类
 */
@Data
@TableName("user_blacklist")
public class UserBlacklist {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID(拉黑者)
     */
    private Long userId;

    /**
     * 被拉黑的用户ID
     */
    private Long blockedUserId;

    /**
     * 拉黑原因
     */
    private String reason;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
