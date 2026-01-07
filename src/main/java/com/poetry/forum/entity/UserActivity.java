package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户动态实体类
 */
@Data
@TableName("user_activity")
public class UserActivity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 动态类型: PUBLISH_WORK(发布作品), PUBLISH_POST(发帖),
     *          COMMENT(评论), LIKE(点赞), FOLLOW(关注),
     *          UNLOCK_ACHIEVEMENT(解锁成就)
     */
    private String activityType;

    /**
     * 动态描述
     */
    private String description;

    /**
     * 关联实体类型(WORK, POST, USER等)
     */
    private String entityType;

    /**
     * 关联实体ID
     */
    private Long entityId;

    /**
     * 实体标题(冗余字段,便于展示)
     */
    private String entityTitle;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
