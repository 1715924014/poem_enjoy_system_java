package com.poetry.forum.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 诗词列表返回VO
 */
@Data
public class PoemListVO {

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
     * 诗词内容(前两句或摘要)
     */
    private String content;

    /**
     * 分类
     */
    private String category;

    /**
     * 主题
     */
    private String theme;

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
     * 创建时间
     */
    private LocalDateTime createdAt;
}
