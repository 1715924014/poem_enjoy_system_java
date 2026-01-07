package com.poetry.forum.service;

import com.poetry.forum.dto.response.LeaderboardVO;
import com.poetry.forum.entity.User;

import java.util.List;

/**
 * 飞花令排行榜服务
 */
public interface FlyingFlowerLeaderboardService {

    /**
     * 获取排行榜
     * @param period 周期(daily/weekly/monthly/all)
     * @param limit 返回数量
     * @return 排行榜列表
     */
    List<LeaderboardVO> getLeaderboard(String period, Integer limit);

    /**
     * 更新玩家排名
     * @param userId 用户ID
     * @param gameId 游戏ID
     * @param isWin 是否获胜
     * @param rounds 回合数
     */
    void updatePlayerRanking(Long userId, Long gameId, Boolean isWin, Integer rounds);

    /**
     * 获取用户排名
     * @param userId 用户ID
     * @param period 周期
     * @return 用户排名信息
     */
    LeaderboardVO getUserRanking(Long userId, String period);
}
