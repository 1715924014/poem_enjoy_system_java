package com.poetry.forum.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 创建帖子请求
 */
@Data
public class CreatePostRequest {

    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空")
    @Size(min = 1, max = 200, message = "标题长度1-200字符")
    private String title;

    /**
     * 内容
     */
    @NotBlank(message = "内容不能为空")
    @Size(min = 1, max = 10000, message = "内容长度1-10000字符")
    private String content;

    /**
     * 类型: discussion-讨论 appreciation-赏析 creation-创作
     */
    @NotBlank(message = "类型不能为空")
    @Pattern(regexp = "discussion|appreciation|creation", message = "类型只能是discussion/appreciation/creation")
    private String type;

    /**
     * 标签列表(最多5个)
     */
    @Size(max = 5, message = "标签最多5个")
    private List<String> tags;

    /**
     * 图片URLs(最多9张)
     */
    @Size(max = 9, message = "图片最多9张")
    private List<String> images;
}
