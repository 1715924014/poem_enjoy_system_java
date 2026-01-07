package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知实体类
 * 注意: 数据库字段为user_id/receiver_id, related_type/related_id
 */
@Data
@TableName("notification")
public class Notification {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 接收者ID
     * 数据库字段名: user_id
     */
    @TableField("user_id")
    private Long receiverId;

    /**
     * 发送者ID(可为空,系统通知)
     */
    private Long senderId;

    /**
     * 通知类型: FOLLOW(关注), LIKE(点赞), COMMENT(评论),
     *          ACHIEVEMENT(成就), SYSTEM(系统)
     */
    private String type;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 关联实体类型(POST, WORK, USER等)
     * 数据库字段名: related_type
     */
    @TableField("related_type")
    private String entityType;

    /**
     * 关联实体ID
     * 数据库字段名: related_id
     */
    @TableField("related_id")
    private Long entityId;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
