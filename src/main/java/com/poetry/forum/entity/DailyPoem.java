package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日一诗实体类
 */
@Data
@TableName("daily_poem")
public class DailyPoem {

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 诗词ID
     */
    private Long poemId;

    /**
     * 展示日期
     */
    private LocalDate displayDate;

    /**
     * 推荐理由
     */
    private String reason;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
