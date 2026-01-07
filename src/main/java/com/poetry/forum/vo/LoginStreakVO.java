package com.poetry.forum.vo;

import lombok.Data;

import java.time.LocalDate;

/**
 * 连续登录VO
 */
@Data
public class LoginStreakVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 登录日期
     */
    private LocalDate loginDate;

    /**
     * 当前连续登录天数
     */
    private Integer currentStreak;

    /**
     * 最大连续登录天数
     */
    private Integer maxStreak;
}
