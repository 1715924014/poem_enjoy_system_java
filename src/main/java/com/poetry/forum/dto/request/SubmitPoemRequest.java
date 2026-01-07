package com.poetry.forum.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 提交诗句请求
 */
@Data
public class SubmitPoemRequest {

    /**
     * 诗句内容
     */
    @NotBlank(message = "诗句内容不能为空")
    private String content;
}
