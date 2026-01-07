package com.poetry.forum.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 创建作品请求DTO
 */
@Data
public class CreateWorkRequest {

    @NotBlank(message = "标题不能为空")
    @Size(min = 1, max = 100, message = "标题长度1-100字符")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Size(min = 1, max = 5000, message = "内容长度1-5000字符")
    private String content;

    private String cipai;  // 词牌名(可选)

    @Pattern(regexp = "draft|published", message = "状态只能是draft或published")
    private String status;  // draft草稿/published发布
}
