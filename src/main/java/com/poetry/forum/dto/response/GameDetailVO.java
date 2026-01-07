package com.poetry.forum.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 游戏详情VO
 */
@Data
public class GameDetailVO {

    private Long id;
    private String mode;
    private String status;
    private String keyword;
    private String roomCode;
    private Integer currentRound;
    private Long currentPlayerId;
    private Long winnerId;
    private String finishReason;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime createdAt;

    /**
     * 玩家列表
     */
    private List<PlayerInfo> players;

    /**
     * 最近回合记录
     */
    private List<RoundVO> recentRounds;

    @Data
    public static class PlayerInfo {
        private Long id;
        private Long userId;
        private String username;
        private String avatar;
        private Integer level;
        private Boolean isAi;
        private Integer turnOrder;
    }
}
