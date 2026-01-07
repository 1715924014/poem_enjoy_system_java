package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户等级配置实体类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
@Data
@TableName("user_level_config")
public class UserLevelConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 等级
     */
    @TableId(value = "level", type = IdType.INPUT)
    private Integer level;

    /**
     * 等级名称
     */
    private String name;

    /**
     * 所需经验值
     */
    private Integer expRequired;

    /**
     * 等级图标
     */
    private String icon;

    /**
     * 等级颜色
     */
    private String color;

    /**
     * 等级特权(JSON格式)
     */
    private String privileges;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}