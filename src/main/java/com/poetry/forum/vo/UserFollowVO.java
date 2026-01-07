package com.poetry.forum.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户关注VO
 */
@Data
public class UserFollowVO {

    /**
     * 关注关系ID
     */
    private Long followId;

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
     * 是否互相关注
     */
    private Boolean isMutual;

    /**
     * 关注时间
     */
    private LocalDateTime followedAt;
}
