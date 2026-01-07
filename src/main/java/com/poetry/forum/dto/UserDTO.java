package com.poetry.forum.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户DTO
 */
@Data
public class UserDTO {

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
    private String avatar;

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
     * 用户角色
     */
    private String role;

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
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 注册时间
     */
    private LocalDateTime createdAt;
}
