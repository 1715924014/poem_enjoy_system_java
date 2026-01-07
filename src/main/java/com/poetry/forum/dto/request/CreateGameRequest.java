package com.poetry.forum.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 创建游戏请求
 */
@Data
public class CreateGameRequest {

    /**
     * 关键字(单个汉字)
     */
    @NotBlank(message = "关键字不能为空")
    @Pattern(regexp = "^[\u4e00-\u9fa5]$", message = "关键字必须是单个汉字")
    private String keyword;

    /**
     * 游戏模式: ai=人机对战, pvp=玩家对战
     */
    @NotBlank(message = "游戏模式不能为空")
    @Pattern(regexp = "ai|pvp", message = "游戏模式只能是ai或pvp")
    private String mode;
}
