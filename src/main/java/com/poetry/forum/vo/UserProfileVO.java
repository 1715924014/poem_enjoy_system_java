package com.poetry.forum.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户主页VO
 */
@Data
public class UserProfileVO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatarUrl;

    /**
     * 性别
     */
    private String gender;

    /**
     * 所在地
     */
    private String location;

    /**
     * 个人简介
     */
    private String bio;

    /**
     * 等级
     */
    private Integer level;

    /**
     * 积分
     */
    private Integer points;

    /**
     * 经验值
     */
    private Integer exp;

    /**
     * 关注数
     */
    private Integer followingCount;

    /**
     * 粉丝数
     */
    private Integer followersCount;

    /**
     * 作品数
     */
    private Integer worksCount;

    /**
     * 帖子数
     */
    private Integer postsCount;

    /**
     * 连续登录天数
     */
    private Integer loginStreak;

    /**
     * 成就数
     */
    private Integer achievementsCount;

    /**
     * 注册时间
     */
    private LocalDateTime createdAt;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 最近作品
     */
    private List<SimpleWorkVO> recentWorks;

    /**
     * 最近帖子
     */
    private List<SimplePostVO> recentPosts;

    /**
     * 已解锁成就
     */
    private List<SimpleAchievementVO> unlockedAchievements;

    /**
     * 简单作品VO
     */
    @Data
    public static class SimpleWorkVO {
        private Long id;
        private String title;
        private String content;
        private Integer views;
        private Integer likesCount;
        private LocalDateTime createdAt;
    }

    /**
     * 简单帖子VO
     */
    @Data
    public static class SimplePostVO {
        private Long id;
        private String title;
        private Integer views;
        private Integer likesCount;
        private LocalDateTime createdAt;
    }

    /**
     * 简单成就VO
     */
    @Data
    public static class SimpleAchievementVO {
        private Long id;
        private String name;
        private String iconUrl;
        private LocalDateTime unlockedAt;
    }
}
