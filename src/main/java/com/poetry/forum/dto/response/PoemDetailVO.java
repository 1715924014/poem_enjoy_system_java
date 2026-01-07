package com.poetry.forum.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 诗词详情返回VO
 */
@Data
public class PoemDetailVO {

    /**
     * 诗词ID
     */
    private Long id;

    /**
     * 诗题
     */
    private String title;

    /**
     * 作者
     */
    private String author;

    /**
     * 朝代
     */
    private String dynasty;

    /**
     * 诗词内容(完整)
     */
    private String content;

    /**
     * 译文
     */
    private String translation;

    /**
     * 赏析
     */
    private String appreciation;

    /**
     * 注释
     */
    private String annotations;

    /**
     * 分类
     */
    private String category;

    /**
     * 主题
     */
    private String theme;

    /**
     * 标签
     */
    private String tags;

    /**
     * 难度等级
     */
    private Integer difficulty;

    /**
     * 是否经典
     */
    private Integer isClassic;

    /**
     * 浏览数
     */
    private Integer viewCount;

    /**
     * 收藏数
     */
    private Integer collectCount;

    /**
     * 当前用户是否已收藏
     */
    private Boolean collected;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
