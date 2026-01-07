package com.poetry.forum.dto.request;

import com.poetry.forum.dto.request.base.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帖子查询请求
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PostQueryRequest extends PageRequest {

    /**
     * 类型筛选: discussion/appreciation/creation
     */
    private String type;

    /**
     * 标签筛选
     */
    private String tag;

    /**
     * 排序方式: latest/hot/pinned
     */
    private String sort;
}
