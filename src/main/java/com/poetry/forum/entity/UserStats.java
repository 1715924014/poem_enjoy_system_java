package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户统计实体类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Data
@TableName("user_stats")
public class UserStats implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(value = "user_id")
    private Long userId;

    /**
     * 作品数量
     */
    private Integer worksCount;

    /**
     * 帖子数量
     */
    private Integer postsCount;

    /**
     * 评论数量
     */
    private Integer commentsCount;

    /**
     * 粉丝数量
     */
    private Integer followersCount;

    /**
     * 关注数量
     */
    private Integer followingCount;

    /**
     * 收到的赞
     */
    private Integer likesReceived;

    /**
     * 总浏览量
     */
    private Integer totalViews;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}