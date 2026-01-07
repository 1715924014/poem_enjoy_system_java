package com.poetry.forum.dto.request;

import lombok.Data;

import javax.validation.constraints.Min;

/**
 * 诗词查询请求DTO
 */
@Data
public class PoemQueryRequest {

    /**
     * 页码
     */
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;

    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小必须大于0")
    private Integer pageSize = 20;

    /**
     * 朝代筛选
     */
    private String dynasty;

    /**
     * 分类筛选
     */
    private String category;

    /**
     * 主题筛选
     */
    private String theme;

    /**
     * 作者筛选
     */
    private String author;

    /**
     * 搜索关键词
     */
    private String search;
}
