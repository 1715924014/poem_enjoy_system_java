package com.poetry.forum.service;

/**
 * 用户统计更新服务接口
 */
public interface UserStatsUpdateService {

    /**
     * 增加关注数
     */
    void incrementFollowingCount(Long userId);

    /**
     * 减少关注数
     */
    void decrementFollowingCount(Long userId);

    /**
     * 增加粉丝数
     */
    void incrementFollowersCount(Long userId);

    /**
     * 减少粉丝数
     */
    void decrementFollowersCount(Long userId);

    /**
     * 增加作品数
     */
    void incrementWorksCount(Long userId);

    /**
     * 增加帖子数
     */
    void incrementPostsCount(Long userId);

    /**
     * 增加点赞数
     */
    void incrementLikesCount(Long userId);

    /**
     * 减少点赞数
     */
    void decrementLikesCount(Long userId);

    /**
     * 增加评论数
     */
    void incrementCommentsCount(Long userId);

    /**
     * 增加游戏数
     */
    void incrementGamesCount(Long userId);

    /**
     * 增加成就数
     */
    void incrementAchievementsCount(Long userId);

    /**
     * 增加连续登录天数
     */
    void incrementLoginStreak(Long userId);

    /**
     * 更新用户积分
     */
    void updatePoints(Long userId, Integer delta);
}
