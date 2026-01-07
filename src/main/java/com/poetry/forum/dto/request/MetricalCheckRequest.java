package com.poetry.forum.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 格律检查请求
 */
@Data
public class MetricalCheckRequest {

    private String content;

    @NotBlank(message = "诗词内容不能为空")
    @Size(min = 1, max = 1000, message = "诗词内容长度必须在1-1000之间")
    private String poemType;

    private String rhymeScheme;

    private Boolean strictMode = false;
}
