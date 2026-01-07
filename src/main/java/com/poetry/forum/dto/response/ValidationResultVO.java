package com.poetry.forum.dto.response;

import lombok.Data;

/**
 * 诗句验证结果VO
 */
@Data
public class ValidationResultVO {

    /**
     * 是否有效
     */
    private Boolean valid;

    /**
     * 验证消息
     */
    private String message;

    /**
     * 诗词来源(如"春晓·孟浩然")
     */
    private String poemSource;

    /**
     * 诗词标题
     */
    private String poemTitle;

    /**
     * 诗词作者
     */
    private String poemAuthor;

    /**
     * 诗词朝代
     */
    private String poemDynasty;

    /**
     * 是否为AI提交
     */
    private Boolean isAi;
}
