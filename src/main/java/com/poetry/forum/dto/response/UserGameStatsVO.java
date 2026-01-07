package com.poetry.forum.dto.response;

import lombok.Data;

/**
 * 用户游戏统计VO
 */
@Data
public class UserGameStatsVO {

    /**
     * 总游戏场次
     */
    private Integer totalGames;

    /**
     * AI模式场次
     */
    private Integer aiGames;

    /**
     * PVP模式场次
     */
    private Integer pvpGames;

    /**
     * 胜利场次
     */
    private Integer wins;

    /**
     * 失败场次
     */
    private Integer losses;

    /**
     * 胜率(百分比)
     */
    private Double winRate;

    /**
     * 最高回合数
     */
    private Integer maxRounds;

    /**
     * 总回合数
     */
    private Integer totalRounds;

    /**
     * 平均回合数
     */
    private Double avgRounds;

    /**
     * 当前连胜场数
     */
    private Integer currentWinStreak;

    /**
     * 最高连胜场数
     */
    private Integer maxWinStreak;
}
