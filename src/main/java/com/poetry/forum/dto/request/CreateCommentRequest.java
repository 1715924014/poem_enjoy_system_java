package com.poetry.forum.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 创建评论请求
 */
@Data
public class CreateCommentRequest {

    /**
     * 评论内容
     */
    @NotBlank(message = "评论内容不能为空")
    @Size(min = 1, max = 1000, message = "评论长度1-1000字符")
    private String content;

    /**
     * 回复的父评论ID(可选)
     */
    private Long parentId;

    /**
     * 回复的具体评论ID(可选)
     */
    private Long replyToId;

    /**
     * 评论图片(最多3张)
     */
    @Size(max = 3, message = "评论图片最多3张")
    private List<String> images;
}
