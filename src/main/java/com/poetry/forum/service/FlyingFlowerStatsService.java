package com.poetry.forum.service;

import com.poetry.forum.dto.response.GameStatsVO;
import com.poetry.forum.dto.response.UserGameStatsVO;

/**
 * 飞花令游戏统计服务
 */
public interface FlyingFlowerStatsService {

    /**
     * 获取用户游戏统计
     * @param userId 用户ID
     * @return 用户统计数据
     */
    UserGameStatsVO getUserStats(Long userId);

    /**
     * 获取全局游戏统计
     * @return 全局统计数据
     */
    GameStatsVO getGlobalStats();

    /**
     * 更新用户统计数据
     * @param userId 用户ID
     * @param isWin 是否获胜
     * @param rounds 回合数
     * @param mode 游戏模式(ai/pvp)
     */
    void updateUserStats(Long userId, Boolean isWin, Integer rounds, String mode);

    /**
     * 增加全局游戏计数
     * @param mode 游戏模式
     * @param finishReason 完成原因
     */
    void incrementGlobalStats(String mode, String finishReason);
}
