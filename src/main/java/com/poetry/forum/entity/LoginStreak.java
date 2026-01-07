package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 连续登录记录实体类
 */
@Data
@TableName("login_streak")
public class LoginStreak {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 当前连续登录天数
     */
    private Integer currentStreak;

    /**
     * 最大连续登录天数
     */
    private Integer maxStreak;

    /**
     * 最后登录日期
     * 数据库字段名: last_login_date
     */
    @TableField("last_login_date")
    private LocalDate lastLoginDate;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
