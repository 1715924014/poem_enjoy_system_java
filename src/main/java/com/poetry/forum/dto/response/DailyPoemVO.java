package com.poetry.forum.dto.response;

import lombok.Data;

import java.time.LocalDate;

/**
 * 每日一诗返回VO
 */
@Data
public class DailyPoemVO {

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
     * 诗词内容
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
     * 展示日期
     */
    private LocalDate displayDate;

    /**
     * 推荐理由
     */
    private String reason;
}
