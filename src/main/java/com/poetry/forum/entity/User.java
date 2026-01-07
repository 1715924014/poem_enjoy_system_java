package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Data
@TableName("`user`")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 微信小程序openid
     */
    private String openid;

    /**
     * 微信unionid
     */
    private String unionid;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 用户昵称
     */
    private String username;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 性别：0-未知 1-男 2-女
     */
    private Integer gender;

    /**
     * 地理位置
     */
    private String location;

    /**
     * 个人简介
     */
    private String bio;

    /**
     * 用户等级(1-10)
     */
    private Integer level;

    /**
     * 经验值
     */
    private Integer exp;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatarUrl;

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
     * 点赞数
     */
    private Integer likesCount;

    /**
     * 评论数
     */
    private Integer commentsCount;

    /**
     * 游戏数
     */
    private Integer gamesCount;

    /**
     * 成就数
     */
    private Integer achievementsCount;

    /**
     * 连续登录天数
     */
    private Integer loginStreak;

    /**
     * 积分
     */
    private Integer points;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 状态：0-禁用 1-正常
     */
    private Integer status;

    /**
     * 用户角色：user-普通用户 admin-管理员 super_admin-超级管理员 moderator-版主
     */
    private String role;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginAt;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}