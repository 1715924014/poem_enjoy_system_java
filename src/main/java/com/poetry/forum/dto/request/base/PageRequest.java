package com.poetry.forum.dto.request.base;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * 分页请求基类
 */
@Data
public class PageRequest {

    /**
     * 页码(从1开始)
     */
    @Min(value = 1, message = "页码最小为1")
    private Integer page = 1;

    /**
     * 每页数量
     */
    @Min(value = 1, message = "每页最少1条")
    @Max(value = 100, message = "每页最多100条")
    private Integer pageSize = 10;
}
