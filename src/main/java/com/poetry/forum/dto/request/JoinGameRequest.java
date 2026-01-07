package com.poetry.forum.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 加入游戏请求
 */
@Data
public class JoinGameRequest {

    /**
     * 房间号
     */
    @NotBlank(message = "房间号不能为空")
    private String roomCode;
}
