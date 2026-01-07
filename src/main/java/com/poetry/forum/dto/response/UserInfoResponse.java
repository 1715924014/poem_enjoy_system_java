package com.poetry.forum.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.poetry.forum.entity.UserStats;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息响应DTO
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Data
public class UserInfoResponse implements Serializable {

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
     * 经验值
     */
    private Integer exp;

    /**
     * 下一等级所需经验值
     */
    private Integer nextLevelExp;

    /**
     * 升级进度(0-100)
     */
    private Integer levelProgress;

    /**
     * 用户统计
     */
    private UserStats stats;

    /**
     * 最后登录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastLoginAt;

    /**
     * 注册时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}