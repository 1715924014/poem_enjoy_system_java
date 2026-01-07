package com.poetry.forum.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户推荐VO
 *
 * @author Poetry Forum Team
 * @since 2025-01-07
 */
@Data
public class UserRecommendVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String username;

    /**
     * 头像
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
     * 用户等级
     */
    private Integer level;

    /**
     * 等级名称
     */
    private String levelName;

    /**
     * 等级颜色
     */
    private String levelColor;

    /**
     * 推荐理由
     */
    private String reason;

    /**
     * 共同关注数
     */
    private Integer mutualFollowCount;

    /**
     * 相似度评分（0-100）
     */
    private Integer similarityScore;
}
