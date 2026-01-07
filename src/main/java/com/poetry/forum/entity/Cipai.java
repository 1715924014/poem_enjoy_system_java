package com.poetry.forum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 词牌配置实体类
 */
@Data
@TableName("cipai")
public class Cipai {

    /**
     * 词牌ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 词牌名
     */
    private String name;

    /**
     * 别名
     */
    private String alias;

    /**
     * 格律模式
     */
    private String pattern;

    /**
     * 字数
     */
    private Integer wordCount;

    /**
     * 描述
     */
    private String description;

    /**
     * 示例
     */
    private String example;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
