package com.poetry.forum.service;

/**
 * 飞花令游戏超时处理服务
 */
public interface FlyingFlowerTimeoutService {

    /**
     * 检查并处理超时游戏
     * 定时任务调用,每10秒执行一次
     */
    void checkTimeoutGames();

    /**
     * 处理单个游戏超时
     * @param gameId 游戏ID
     */
    void handleGameTimeout(Long gameId);

    /**
     * 更新游戏最后操作时间
     * @param gameId 游戏ID
     */
    void updateLastActionTime(Long gameId);

    /**
     * 检查游戏是否超时
     * @param gameId 游戏ID
     * @return 是否超时
     */
    boolean isGameTimeout(Long gameId);
}
