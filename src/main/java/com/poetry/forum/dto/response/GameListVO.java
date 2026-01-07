package com.poetry.forum.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 游戏列表VO
 */
@Data
public class GameListVO {

    private Long id;
    private String mode;
    private String status;
    private String keyword;
    private String roomCode;
    private Integer currentRound;
    private LocalDateTime startedAt;
    private LocalDateTime createdAt;

    /**
     * 玩家信息(简化)
     */
    private String player1Name;
    private String player2Name;
}
