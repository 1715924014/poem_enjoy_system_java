package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子实体类
 */
@Data
@TableName("post")
public class Post {

    /**
     * 帖子ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 作者ID
     */
    private Long userId;

    /**
     * 类型: discussion-讨论  appreciation-赏析  creation-创作
     */
    private String type;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 图片URLs(JSON数组)
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private List<String> images;

    /**
     * 标签(JSON数组,最多5个)
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private List<String> tags;

    /**
     * 作者昵称(冗余字段)
     */
    private String authorName;

    /**
     * 作者头像(冗余字段)
     */
    private String authorAvatar;

    /**
     * 是否精华: 0-否 1-是
     */
    private Integer isPinned;

    /**
     * 是否置顶: 0-否 1-是
     */
    private Integer isTop;

    /**
     * 状态: 0-删除 1-正常 2-审核中
     */
    private Integer status;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 浏览数
     */
    private Integer viewCount;

    /**
     * 热度分数
     */
    private Double hotScore;

    /**
     * 分享数
     */
    private Integer shareCount;

    /**
     * 最后评论时间
     */
    private LocalDateTime lastCommentAt;

    /**
     * 删除时间
     */
    private LocalDateTime deletedAt;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
