package com.poetry.forum.dto.response;

import lombok.Data;

/**
 * 全局游戏统计VO
 */
@Data
public class GameStatsVO {

    /**
     * 总游戏场次
     */
    private Long totalGames;

    /**
     * 进行中的游戏数
     */
    private Long playingGames;

    /**
     * AI模式总场次
     */
    private Long aiGames;

    /**
     * PVP模式总场次
     */
    private Long pvpGames;

    /**
     * 今日游戏场次
     */
    private Long todayGames;

    /**
     * 完成原因统计
     */
    private FinishReasonStats finishReasonStats;

    /**
     * 完成原因统计
     */
    @Data
    public static class FinishReasonStats {
        /**
         * 诗句无效结束
         */
        private Long invalidPoem;

        /**
         * 超时结束
         */
        private Long timeout;

        /**
         * 正常完成(某方无诗可对)
         */
        private Long normal;

        /**
         * 放弃游戏
         */
        private Long surrender;
    }
}
